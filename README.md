# Ícone Email

Widget Android com fundo transparente. O ícone fica parado e pisca enquanto houver notificação de email na barra. Um toque abre o app de email.

## Gerar o APK
1. Envie esta pasta para um repositório no GitHub (com a pasta oculta `.github`).
2. O GitHub Actions gera o APK e o coloca em **Releases**.

## Instalar
1. No celular, abra o release, baixe `icone-email.apk` e instale.
2. Abra o app e toque em **Liberar acesso às notificações**.
   No Android 13 ou mais novo, se a opção estiver bloqueada: Configurações > Apps > Ícone Email > menu ⋮ > **Permitir configurações restritas**, e tente de novo.
3. Toque em **Adicionar à tela inicial** e depois em **Testar**.

## Observações
- O app de email precisa estar com as notificações ligadas.
- O ícone para quando a notificação some (email aberto ou notificação dispensada).
- O app não tem permissão de internet e não guarda o conteúdo das notificações.
- `app/teste.keystore` é uma chave de teste com senha pública. Não use para publicar na Play Store.
