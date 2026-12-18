# RoboBuddy 🤖

Mascote virtual flutuante para Android. Um robozinho branco e azul que pode caminhar pela tela, ser arrastado e reagir ao toque.

## Recursos da primeira versão
- Permissão explícita de sobreposição do Android.
- Robô desenhado em tempo real (sem imagens externas).
- Caminhada animada, olhos luminosos, aceno e reação ao toque.
- Arrastar o mascote pela tela.
- Serviço em primeiro plano com notificação para manter o mascote ativo.
- Workflow GitHub Actions para compilar e publicar o APK como artefato.

## Como compilar
Abra a aba **Actions**, execute **Build RoboBuddy APK** e baixe o artefato `RoboBuddy-debug-apk`.

## Instalação
Instale o APK no Android. Na primeira utilização, permita "Exibir sobre outros apps" nas configurações do Android e volte ao RoboBuddy para iniciar o mascote.

> A primeira versão é um protótipo funcional 2D desenhado por código. O modo sobreposição depende da autorização do Android e pode ser restringido por alguns fabricantes. O app não lê notificações, mensagens ou conteúdo de outros aplicativos.
