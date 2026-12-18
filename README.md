# RoboBuddy 🤖

Mascote virtual flutuante para Android. Um robozinho branco e azul que pode caminhar pela tela, ser arrastado e reagir ao toque.

## Aplicativo Android
- Permissão explícita de sobreposição do Android.
- Robô desenhado em tempo real, com caminhada, olhos luminosos e aceno.
- Serviço em primeiro plano com notificação.
- Workflow GitHub Actions para compilar o APK.

## RoboBuddy IA 2.0 — servidor
O diretório `server/` contém a API Node.js que conecta o aplicativo à OpenAI usando a Responses API. A chave fica exclusivamente no servidor, nunca no APK ou no repositório.

### Publicar o servidor no Railway
1. Crie um novo projeto no Railway e escolha **Deploy from GitHub Repo**.
2. Selecione `mjkvasconcelos-eng/RoboBuddy`.
3. Nas configurações do serviço, defina **Root Directory** como `/server`.
4. Configure as variáveis:
   - `OPENAI_API_KEY`: sua chave secreta criada em https://platform.openai.com/api-keys
   - `OPENAI_MODEL`: `gpt-4.1-mini` (ou outro modelo habilitado na sua conta)
5. Faça o deploy. O serviço escuta a porta fornecida automaticamente por `PORT`.
6. Teste a URL gerada acrescentando `/health`. O retorno deve indicar `ok: true` e `configured: true`.

O endpoint de conversa é `POST /chat`, com JSON no formato:
```json
{
  "history": [
    { "role": "user", "content": "Olá, RoboBuddy!" }
  ]
}
```

Resposta esperada:
```json
{ "reply": "Olá! Que bom falar com você!" }
```

**Segurança:** nunca coloque a chave OpenAI em arquivos do Android, no GitHub, em mensagens ou no APK. Cadastre-a somente nas variáveis privadas do Railway. O servidor já aplica limite básico de requisições e tamanho do histórico; antes de abrir o serviço publicamente para muitos usuários, será necessário adicionar autenticação de usuário e limites de uso por conta.

### Custos
O uso da OpenAI API é cobrado separadamente da assinatura ChatGPT. Confira faturamento e limites de uso no painel da plataforma antes de ativar.

## Como compilar o APK
Abra a aba **Actions**, execute **Build RoboBuddy APK** e baixe o artefato publicado pelo workflow.

## Instalação
Instale o APK no Android. Na primeira utilização, permita "Exibir sobre outros apps" nas configurações do Android e volte ao RoboBuddy para iniciar o mascote.

> O mascote é um protótipo 2D. O Android exige autorização explícita para sobreposição e limita ações que um app pode executar em outros aplicativos.
