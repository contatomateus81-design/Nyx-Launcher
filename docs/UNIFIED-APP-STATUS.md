# Integração do aplicativo único Nyx

Atualizado em 2026-12-30.

## Estratégia adotada

A base upstream `siwode1/samp-mobile` já contém o launcher, Activity do jogo, cliente nativo SA-MP, CLEO, ModLoader, telas de gerenciamento e carregamento de AML/MonetLoader. Para evitar manter dois APKs sem relação, o overlay de integração prepara o módulo upstream como o aplicativo final Nyx.

O script `scripts/prepare-nyx-unified-app.sh` é executado no checkout do CI e:
- troca o `applicationId` para `com.nyxlauncher.app` sem alterar os pacotes Java/JNI upstream;
- mantém o launcher upstream e a Activity de jogo no mesmo APK;
- aplica o background 16:9 da Nyx e o ícone enviado ao repositório;
- aplica a paleta roxa e os rótulos Nyx;
- mantém os recursos e gerenciadores de mods da base.

O script `scripts/prepare-samp-mobile.sh` continua corrigindo os includes BASS para o filesystem Linux, sem modificar o commit do submódulo.

## O que o build unificado significa

O workflow passa a gerar `nyx-launcher-unified-debug.apk`, um único APK com identidade Nyx e código de launcher/engine no mesmo aplicativo. Como os arquivos proprietários do GTA SA não são armazenados no repositório, o CI usa `-PskipGtasaCheck=true`.

Esse artefato pode validar instalação, identidade visual e abertura do launcher, mas não deve ser tratado como cliente jogável. O início real do motor ainda depende dos arquivos de jogo Android v2.10 compatíveis, fornecidos localmente pelo usuário a partir de uma cópia autorizada.

## Pendências antes de teste de gameplay

1. Obter localmente os arquivos de runtime GTA SA Android v2.10 compatíveis e preparar o pacote de dados exigido pela base.
2. Confirmar se o fluxo de importação de dados e o atualizador upstream se comportam corretamente com o novo applicationId.
3. Compilar e instalar o APK unificado em aparelho compatível.
4. Validar inicialização do motor, renderização, áudio, controles, conexão e spawn em servidor de teste.
5. Validar CLEO, AML, MonetLoader e ModLoader, primeiro isoladamente e depois em combinações.
6. Investigar separadamente 0.3.DL e sistemas personalizados; a compilação não comprova compatibilidade de protocolo.

## Segurança e licenças

Não adicionar APK comercial, bibliotecas proprietárias, dados do jogo, chaves ou arquivos privados ao Git ou aos artefatos públicos. Preservar GPL-3.0 e avisos das dependências. O overlay modifica o checkout do submódulo apenas durante o build e não reescreve o commit upstream.
