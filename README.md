# NOVA EDITOR — Android MVP

Primeira base nativa do NOVA EDITOR, pensada para desenvolvimento pelo celular e compilação gratuita na nuvem.

## O que já está implementado

- Projeto Android nativo em Kotlin + Jetpack Compose.
- Seletor de vídeo do Android Photo Picker (sem pedir acesso amplo à galeria).
- Pré-visualização e reprodução com Media3 ExoPlayer.
- Seleção de trecho por controle de início/fim.
- Exportação MP4 do trecho selecionado usando Media3 Transformer.
- Compartilhamento do arquivo exportado.
- Interface escura original em português.

## O que ainda NÃO está implementado

Timeline multi-faixa, divisão de vários clipes, títulos renderizados, filtros, keyframes, efeitos avançados e recursos de IA. Eles serão desenvolvidos em etapas seguintes. Esta versão inicial não deve ser confundida com um editor completo.

## Gerar APK sem computador

1. Crie uma conta gratuita no GitHub.
2. Crie um repositório novo chamado `nova-editor`.
3. Envie todos os arquivos desta pasta para a raiz do repositório, mantendo as pastas.
4. Abra a aba **Actions** do repositório.
5. Permita GitHub Actions, se o GitHub pedir.
6. O workflow `Build NOVA EDITOR APK` compila automaticamente quando houver push. Também pode ser iniciado em **Actions > Build NOVA EDITOR APK > Run workflow**.
7. Quando terminar, abra a execução concluída e baixe o artefato `nova-editor-debug-apk`.
8. Extraia o ZIP do artefato e instale `app-debug.apk` no Android.

O GitHub Actions oferece cotas gratuitas que dependem do tipo de conta/repositório e podem mudar. A compilação pode consumir minutos dessas cotas.

## Requisitos técnicos

- Android minSdk 26
- compileSdk 35
- JDK 17
- Gradle 8.9
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Media3 1.5.1

## Observação

A primeira compilação baixa dependências e pode demorar. O app salva os vídeos exportados na pasta privada externa do aplicativo e permite compartilhá-los pelo menu do Android.
