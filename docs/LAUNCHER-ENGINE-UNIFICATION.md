# Estado da unificação do Launcher e do motor

## Arquitetura observada na base upstream fixada

A base SA-MP Mobile tem duas Activities principais:

- `com.sampmobile.launcher.MainActivity`: interface de servidores, favoritos,
  detalhes, páginas de mods e configurações.
- `com.sampmobile.game.SAMP`: Activity derivada de `GTASA`, responsável por
  inicializar o motor nativo e os frameworks de mods.

O manifesto upstream declara a Activity do jogo em um processo Android separado
(`:game`). Isso significa que não se deve mover a UI ou os carregadores para
outro processo sem testar o ciclo de vida e o acesso às bibliotecas nativas.

## Estratégia de migração

1. Manter a Activity `SAMP` e a inicialização nativa da base como referência.
2. Migrar a identidade e os recursos Nyx para o módulo upstream.
3. Adaptar a interface Nyx como uma camada dentro da Activity de launcher
   upstream, preservando o fluxo de entrada validado pelo cliente.
4. Ligar o perfil de servidor Nyx à API interna de conexão do cliente, sem
   chamar o JNI antigo do Build69.
5. Manter o carregamento AML/Monet após a inicialização do cliente nativo e
   antes do início da renderização do jogo, conforme a sequência upstream.
6. Validar CLEO e ModLoader nativos separadamente; verificar dependências e
   conflitos de cada mod.
7. Só remover a aplicação/protótipo antigo depois que o APK unificado passar
   pelos testes em aparelho.

## Por que a unificação ainda não foi feita automaticamente

O módulo upstream é um Android application completo, não uma biblioteca
Android. Ele tem manifesto, Application ID, Activities, recursos, JNI,
CMake e bibliotecas nativas próprias. Incluir os dois módulos como duas
aplicações Gradle não produz um único APK Nyx.

Uma integração correta precisa modificar a aplicação upstream (ou manter um
fork Nyx dela) e migrar a interface por dentro dessa aplicação. Não é seguro
criar um Intent entre os dois APKs e declarar o motor integrado: a Activity
nativa usa verificações de entrada e inicialização próprias.

## Validação automatizada

O workflow `.github/workflows/android-ci.yml` compila a aplicação Nyx atual,
configura o módulo upstream e executa `:sampmobile:assembleDebug`, incluindo
as partes Java e C++ do cliente. A execução bem-sucedida em 2026-12-30
confirma a compilação do módulo, mas usa `-PskipGtasaCheck=true` e não inclui
os arquivos proprietários do GTA SA. O APK upstream é guardado separadamente
como artefato compile-only e não é um cliente jogável.

O teste de inicialização real, conexão, spawn, áudio, controles e loaders
continua exigindo arquivos de jogo autorizados e um dispositivo Android
compatível.
