# Importação dos dados do GTA San Andreas

O Nyx Launcher não distribui os arquivos proprietários do GTA San Andreas e não
inclui esses arquivos no APK ou no repositório. O usuário precisa fornecer um
pacote extraído de uma cópia do jogo que esteja autorizado a utilizar.

## Versão de referência

A integração atual usa como referência o GTA San Andreas para Android 2.10,
conforme a base SA-MP Mobile fixada em `docs/BASE-IMPORT.md`. Outras versões
não são consideradas compatíveis até que sejam verificadas no dispositivo.

## Como importar

1. Prepare um arquivo ZIP com os diretórios de dados do GTA SA e SA-MP, mantendo
   a estrutura original. O pacote precisa conter, entre outros, os diretórios
   `SAMP/`, `texdb/`, `anim/`, `data/` e `models/`.
2. Abra o Nyx Launcher e entre em Configurações.
3. Na seção de dados do jogo, toque em **Importar pacote ZIP** e selecione o
   arquivo pelo seletor de documentos do Android.
4. Aguarde a extração terminar. O aplicativo informa se os arquivos essenciais
   foram encontrados ou quais ainda estão faltando.

O importador aceita arquivos ZIP com uma pasta externa envolvendo os dados,
por exemplo `gamedata/files/...`, e extrai os diretórios reconhecidos para a
pasta privada do aplicativo. Não é necessário conceder acesso amplo ao
armazenamento do dispositivo.

## Validação e limites

O launcher verifica a presença de arquivos essenciais como
`texdb/gta3.img`, `texdb/samp.img`, `texdb/samp/samp.txt`,
`SAMP/main.scm` e `models/coll/peds.col`. Essa verificação detecta pacotes
incompletos, mas não comprova sozinha a origem ou a versão exata do conteúdo.
Use somente dados compatíveis com a versão de referência 2.10.

A importação prepara os dados no diretório usado pelo cliente de jogo. Ela não
garante, por si só, que o jogo iniciará ou que um servidor aceitará a conexão:
isso ainda depende da compatibilidade do runtime, da arquitetura do aparelho,
do protocolo do servidor e de testes reais no dispositivo.

## Privacidade e segurança

- Os dados ficam no armazenamento privado do Nyx Launcher.
- Os arquivos do GTA não devem ser enviados ao GitHub nem incluídos em artefatos
  públicos do GitHub Actions.
- O importador rejeita caminhos ZIP que tentem sair da pasta de destino e
  preserva arquivos de configuração existentes.
- Um ZIP incompleto pode ser importado parcialmente; nesse caso, o launcher
  informa os arquivos essenciais ausentes.
