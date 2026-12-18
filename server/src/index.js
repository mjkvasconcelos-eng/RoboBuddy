import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";

const app = express();
const port = Number(process.env.PORT || 3000);
const apiKey = process.env.OPENAI_API_KEY;
const model = process.env.OPENAI_MODEL || "gpt-4.1-mini";

app.use(helmet());
app.use(cors());
app.use(express.json({ limit: "32kb" }));
app.use(rateLimit({ windowMs: 15 * 60 * 1000, limit: 30, standardHeaders: "draft-7", legacyHeaders: false }));

app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "RoboBuddy AI", configured: Boolean(apiKey) });
});

app.post("/chat", async (req, res) => {
  if (!apiKey) return res.status(503).json({ error: "O serviço de IA ainda não foi configurado." });

  const rawHistory = Array.isArray(req.body?.history) ? req.body.history : [];
  const history = rawHistory.slice(-12)
    .filter(item => item && ["user", "assistant"].includes(item.role) && typeof item.content === "string")
    .map(item => ({ role: item.role, content: item.content.slice(0, 2000) }));

  if (!history.length || history[history.length - 1].role !== "user") {
    return res.status(400).json({ error: "Envie uma mensagem para conversar com o RoboBuddy." });
  }

  try {
    const upstream = await fetch("https://api.openai.com/v1/responses", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${apiKey}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model,
        store: false,
        instructions: "Você é o RoboBuddy, um mascote robô simpático, prestativo e bem-humorado. Responda em português brasileiro, com naturalidade e clareza. Seja breve quando possível. Nunca diga que executou uma ação no celular se ela não foi realmente executada pelo aplicativo. Se pedirem para abrir um aplicativo, responda de forma curta que o app vai tratar o comando.",
        input: history
      })
    });

    const data = await upstream.json();
    if (!upstream.ok) {
      console.error("OpenAI API error:", upstream.status, data?.error?.type || "unknown");
      return res.status(502).json({ error: "Não consegui falar com a inteligência artificial agora. Tente novamente." });
    }

    const answer = data.output_text || (data.output || [])
      .flatMap(item => item.content || [])
      .filter(part => part.type === "output_text")
      .map(part => part.text)
      .join("\n");

    if (!answer) return res.status(502).json({ error: "A IA não retornou uma resposta. Tente novamente." });
    return res.json({ reply: answer });
  } catch (error) {
    console.error("Chat request failed:", error.message);
    return res.status(500).json({ error: "Falha de conexão. Verifique a internet e tente novamente." });
  }
});

app.listen(port, "0.0.0.0", () => {
  console.log(`RoboBuddy AI server listening on port ${port}`);
});
