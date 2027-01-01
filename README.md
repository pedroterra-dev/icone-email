# Ícone Email

Widget Android com fundo transparente. O ícone fica parado e pisca quando chega email no Gmail. Um toque abre o Gmail e para de piscar.

## Gerar o APK
1. Envie esta pasta para um repositório no GitHub (com a pasta oculta `.github`).
2. O GitHub Actions gera o APK e o coloca em **Releases**.

## Instalar
1. No celular, abra o release, baixe `icone-email.apk` e instale.
2. Abra o app, toque em **Escolher conta do Gmail** e permita a leitura.
3. Toque em **Adicionar à tela inicial** e depois em **Testar**.

## Observações
- Funciona com o app Gmail, pela API pública de marcadores dele: https://developers.google.com/workspace/gmail/android
- O app lê só a contagem de não lidos, nunca os emails, e não tem permissão de internet.
- O ícone para quando você toca nele ou lê um email.
- `app/teste.keystore` é uma chave de teste com senha pública. Não use para publicar na Play Store.
