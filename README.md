# Alemão Mod Converter — base Android 0.1.0

Este é um projeto-fonte Android inicial, preparado para gerar um APK de teste por GitHub Actions.

## O que já existe
- Aplicativo Android nativo em Kotlin.
- Seletor de arquivos do Android para `.scs` e `.zip`.
- Leitura dos quatro primeiros bytes para identificar a assinatura `SCS#` ou `PK`.
- Workflow de compilação em nuvem que gera `app-debug.apk`.

## O que ainda NÃO existe
- Extração completa HashFS/SCS dentro do aplicativo.
- Recuperação de nomes/caminhos desconhecidos.
- Conversão PMG/PMD para I3D.
- Conversão automática de materiais, texturas ou XML para FS22.
- Motor C++/NDK integrado.

A identificação de cabeçalho é apenas uma verificação inicial, não é conversão.

## Gerar APK pelo GitHub
1. Crie um repositório GitHub vazio chamado `AlemaoModConverter`.
2. Envie todos os arquivos desta pasta para a raiz do repositório.
3. Abra a aba **Actions**.
4. Selecione **Build Android APK** e clique em **Run workflow**.
5. Quando terminar, abra a execução e baixe o artefato `Alemao-Mod-Converter-debug`.

O APK é de depuração e serve para testes. Não publique como versão final.
