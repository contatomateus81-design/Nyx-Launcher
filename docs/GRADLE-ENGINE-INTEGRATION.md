# Integração Gradle do motor SA-MP Mobile

Esta etapa liga a árvore-fonte fixada do cliente ao build Gradle da Nyx de forma
opt-in. O build padrão continua apontando para a aplicação Nyx existente.

## Pré-requisitos

- JDK 17 ou 21
- Gradle 8.13 (wrapper da base upstream)
- Android SDK 35
- Android NDK 25.1.8937393
- CMake 3.22.1
- Submódulo inicializado

```bash
git submodule update --init --recursive
```

## Build da interface Nyx (padrão)

```bash
gradle :app:assembleDebug
```

## Configurar o módulo upstream

```bash
gradle -PincludeSampMobile=true :sampmobile:tasks
```

O módulo upstream é incluído sob o nome Gradle :sampmobile, apontando para
vendor/samp-mobile/app. O catálogo de dependências e os plugins upstream são
ativados somente com -PincludeSampMobile=true.

## Limites desta etapa

- O módulo upstream ainda é um segundo módulo Android application, com o
  applicationId original com.sampmobile.launcher. Não é ainda o APK único
  final com identidade com.nyxlauncher.app.

- O CI agora executa também :sampmobile:assembleDebug com
  -PskipGtasaCheck=true. Isso compila Java/C++ e empacota um APK de validação
  sem os binários/dados proprietários do GTA. Esse artefato não é jogável e
  não deve ser distribuído como cliente final.
- O script scripts/prepare-samp-mobile.sh corrige localmente a diferença
  entre o include <bass.h> e o arquivo upstream Bass.h. A correção é aplicada
  ao checkout do submódulo antes da compilação, sem alterar o commit upstream.

- Nenhum arquivo proprietário do GTA SA é incluído. O empacotamento completo
  exige os arquivos locais autorizados descritos pelo upstream.
- A task :sampmobile:verifyGtasaAssets valida a presença dos arquivos locais.
  Para um dry-run sem empacotar um APK jogável, o upstream oferece
  -PskipGtasaCheck=true.
- Em 2026-12-30, o workflow GitHub Actions executou com sucesso
  :sampmobile:assembleDebug para o commit 0128cdeb7d66aeaa62d7033c362298c06e1ab58a.
  Isso confirma compilação Java/C++ e empacotamento do módulo upstream no CI,
  sem os arquivos proprietários do GTA SA. Não confirma execução no Android.
- O CI passa a guardar também o APK upstream compile-only como artefato
  separado, explicitamente não jogável.
- Não habilitar o botão Jogar: ainda faltam migração do manifesto/identidade,
  unificação do processo de UI e engine, configuração do fluxo de JNI/perfil e
  validação de inicialização, conexão, spawn, controles e carregadores.

A próxima etapa é migrar a UI Nyx e o fluxo de perfil/servidor para o processo
do cliente upstream, mantendo motor e carregadores no mesmo processo.
