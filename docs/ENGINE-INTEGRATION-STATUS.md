# Estado atual da integração Nyx + SA-MP Mobile

Atualizado em 2026-12-30.

## O que já foi validado

- O projeto Nyx continua compilando como APK Android independente.
- O submódulo upstream `siwode1/samp-mobile` está fixado por commit e é carregado no checkout do CI.
- O módulo Gradle upstream é reconhecido quando `-PincludeSampMobile=true` é usado.
- O workflow compilou com sucesso o módulo upstream com `:sampmobile:assembleDebug`, incluindo Java e C++.
- O ajuste de includes BASS é aplicado ao checkout do submódulo no CI; não altera o commit upstream.
- O APK Nyx e o APK upstream compile-only são artefatos distintos.

## O que essa validação NÃO prova

- Não prova que o cliente inicia em um aparelho Android.
- Não prova que o motor GTA SA foi carregado, pois os arquivos proprietários de jogo não são incluídos.
- Não prova conexão a um servidor, spawn, áudio, controles ou retorno ao launcher.
- Não prova compatibilidade real com 0.3.DL, open.mp ou sistemas personalizados de todos os servidores.
- Não prova que CLEO, AML, MonetLoader e ModLoader coexistem sem conflitos em runtime.
- O APK compile-only upstream não deve ser apresentado como APK jogável da Nyx.

## Pendências técnicas — ordem recomendada

### 1. Preparar runtime local autorizado
- Obter/organizar localmente os arquivos de GTA SA Android v2.10 exigidos pela base escolhida, usando uma cópia que o usuário tenha direito de utilizar.
- Validar arquitetura e integridade dos arquivos; não versionar APK comercial, bibliotecas proprietárias, OBB, dados do jogo ou chaves no Git.
- Documentar o procedimento local e manter segredos/arquivos privados fora dos logs e artefatos públicos.

### 2. Unificar identidade e aplicação
- Migrar o applicationId para `com.nyxlauncher.app` sem quebrar providers, authorities, deep links, permissões ou referências JNI.
- Migrar nome, ícone, backgrounds e tema Nyx para o módulo que hospeda o jogo.
- Resolver colisões de recursos, manifestos, dependências e classes entre o protótipo Nyx e a aplicação upstream.
- Manter uma única aplicação instalável; não tratar dois APKs separados como launcher integrado.

### 3. Unificar UI e fluxo de conexão
- Incorporar a UI Nyx à Activity de launcher upstream ou migrar os componentes com um desenho claro de navegação.
- Ligar favoritos, endereço, porta e nickname Nyx ao fluxo real de conexão do cliente.
- Adaptar validação e consulta UDP sem manter dois estados concorrentes.
- Preservar a Activity/processo de jogo upstream e seu ciclo de vida até a integração estar comprovada.

### 4. Integrar e verificar os carregadores
- Confirmar a ordem de inicialização AML e Monet após a biblioteca principal do jogo e antes da renderização, conforme a base.
- Verificar ModLoader nativo e CLEO nativo em runtime.
- Testar cada loader isoladamente e em combinações controladas; registrar versões, ABI, dependências e conflitos.
- Não prometer compatibilidade universal com scripts ou mods de PC.

### 5. Validar protocolo e servidores
- Testar primeiro SA-MP 0.3.7 e open.mp em servidores de teste autorizados.
- Investigar 0.3.DL separadamente; não inferir suporte apenas porque o cliente compila.
- Registrar limitações de sistemas personalizados por servidor e separar adaptações de protocolo da camada de launcher.

### 6. Testar em aparelho e liberar o botão Jogar
- Instalar o APK unificado em aparelho compatível com a ABI escolhida.
- Validar inicialização fria, permissões, importação de dados, renderização, áudio, controles, pausa/retorno, reconexão e encerramento.
- Confirmar conexão e spawn em servidor de teste.
- Executar matriz de testes dos loaders e verificar logs/crashes.
- Só então habilitar o botão Jogar e produzir um APK de teste jogável.

## Próximo marco

O próximo marco de engenharia é a migração controlada da identidade Nyx e da UI para dentro do módulo upstream, mantendo o cliente de jogo como host. Antes de alterar o applicationId ou substituir o launcher upstream, fazer inventário de manifestos, Activities, providers, JNI, recursos e dependências para evitar uma fusão destrutiva.

## Licenças

Preservar GPL-3.0 da base e avisos/licenças de todas as dependências. Arquivos proprietários de GTA SA permanecem fora do repositório e dos artefatos públicos.
