# Plano de integração — Nyx Launcher

## Decisão técnica

Base principal: [siwode1/samp-mobile](https://github.com/siwode1/samp-mobile), fixada inicialmente no commit `9efbebbe5474b793ce66ebb82dab6547dfe1ab95` (branch `main` auditada em 2026-12-29).

A integração será incremental. O repositório Nyx existente não será apagado nem substituído por um force-push. Este plano vive na branch `integration/samp-mobile-base`, criada a partir do `main` da Nyx (`bb262975ec869c0a4d7755b0ac5951f664df781f`).

## O que preservar da Nyx

- Identidade visual, nome, ícone, cores e experiência própria.
- `SampQuery.java`: consulta UDP SA-MP e interpretação das informações do servidor.
- `Build69Profile.java`: validação de endereço, porta e nickname como referência; adaptar a interface nativa ao cliente escolhido, sem reutilizar a JNI específica do Build69.
- Testes e documentação de compatibilidade que continuem válidos.
- O histórico e os arquivos de diagnóstico do protótipo, mantendo claro que a versão atual ainda não é jogável.

## O que adotar da base SA-MP Mobile

- Host Android do jogo e ciclo de vida/superfície de renderização.
- Cliente multiplayer nativo e dependências C++ correspondentes à revisão GTA Android 2.10 suportada pela base.
- Estrutura Java de importação/preparação dos dados do jogo, inicialização e tela de jogo.
- ModLoader nativo integrado ao motor e CLEO nativo já presentes na base.
- Gerenciador de mods e fluxo de configuração.
- Carregamento AML e MonetLoader, respeitando a ordem de inicialização do projeto-base.
- Configuração de build para as ABIs suportadas pela revisão e pelas bibliotecas de cada loader.

## Pontos que exigem adaptação

1. **Identidade e pacote:** migrar o app para `com.nyxlauncher.app` sem quebrar referências Android/JNI, manifest, providers, authorities, nomes de bibliotecas ou carregamento nativo.
2. **Gradle/NDK/CMake:** alinhar versões e tarefas do projeto-base; não misturar configurações antigas do protótipo Build69 com as do cliente 2.10.
3. **Perfil de conexão:** ligar servidor, porta e nickname da Nyx ao mecanismo real de conexão da base. A JNI `nativeConfigure` do Build69 não deve ser chamada contra `libSAMPMOBILE.so`.
4. **Dados GTA:** manter os arquivos proprietários fora do Git. O usuário deverá preparar dados de uma cópia que tenha direito de usar, conforme as instruções e licenças aplicáveis.
5. **Mods:** validar separadamente CLEO, ModLoader, AML e MonetLoader. Não presumir que qualquer mod de PC funciona no Android nem que todos os loaders podem coexistir com qualquer plugin.
6. **Protocolos:** SA-MP 0.3.7 e open.mp serão alvos iniciais de validação. 0.3.DL e modificações específicas de servidores ficam como compatibilidade a investigar e testar; não serão anunciadas como suportadas sem evidência.
7. **Licenças:** preservar GPL-3.0, NOTICE, avisos de copyright e licenças de terceiros. Verificar obrigações de redistribuição antes de publicar APK ou binários.

## Sequência de implementação

### Fase 0 — baseline e inventário
- Fixar os commits auditados e guardar os avisos/licenças.
- Comparar manifest, Gradle, dependências, JNI e pontos de entrada.
- Registrar quais arquivos e bibliotecas são código aberto e quais recursos precisam ser fornecidos externamente.
- Confirmar que a branch de integração compila a base sem customizações, antes de alterar identidade ou loaders.

### Fase 1 — esqueleto funcional
- Trazer a estrutura Android/nativa da base para a branch de integração.
- Renomear applicationId/pacote com cuidado.
- Fazer o app iniciar e abrir o host do jogo com dados legalmente preparados.
- Manter o botão Jogar bloqueado até haver build e teste real bem-sucedidos.

### Fase 2 — identidade Nyx e conexão
- Aplicar tema, ícones, nome e interface Nyx.
- Integrar favoritos, consulta de servidor e perfil.
- Ligar a seleção de servidor à conexão real e testar entrada até o spawn.

### Fase 3 — ecossistema de mods
- Validar primeiro o ModLoader e CLEO nativos da base.
- Validar AML e MonetLoader separadamente, depois em conjunto.
- Implementar estados de ativação, dependências, versões e diagnóstico no gerenciador.
- Não instalar ou executar pacotes de mods sem validação de origem/compatibilidade.

### Fase 4 — compatibilidade e qualidade
- Testar arm64-v8a e armeabi-v7a conforme suporte do aparelho e dos binários.
- Avaliar melhorias de alinhamento de página de 16 KB e testes do fork JohnPeriaX, portando somente mudanças compatíveis.
- Testar SA-MP 0.3.7, open.mp e, em etapa separada, 0.3.DL.
- Verificar controles, áudio, armazenamento, reconexão, retorno ao launcher e estabilidade.

## Critérios para declarar jogável

A Nyx só será marcada como jogável depois de:
- build Android concluído sem erros;
- instalação e inicialização em dispositivo real;
- motor GTA carregado no processo da Nyx;
- conexão a servidor de teste e chegada ao spawn;
- controles, áudio e retorno ao launcher verificados;
- cada loader testado individualmente e as combinações suportadas documentadas.

## Estado atual

Este commit contém apenas o plano de integração. Nenhum código do projeto-base foi copiado, nenhum arquivo existente foi removido e nenhum APK foi compilado ou testado neste passo.
