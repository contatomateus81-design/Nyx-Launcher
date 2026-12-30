# Base SA-MP Mobile integrada ao Nyx Launcher

A base do cliente Android é mantida como submódulo Git em
`vendor/samp-mobile`, fixado no commit:

`9efbebbe5474b793ce66ebb82dab6547dfe1ab95`

Repositório upstream: https://github.com/siwode1/samp-mobile

## Integração atual

O workflow prepara o módulo upstream com a identidade do Nyx e compila um APK
unificado. O aplicativo contém o launcher upstream e o host Android do cliente
SA-MP no mesmo pacote. O script de preparação aplica a identidade visual Nyx,
os recursos em PT-BR e verificações para o fluxo de importação dos dados.

O fluxo de dados já existente funciona assim:

1. O launcher verifica os arquivos essenciais antes de iniciar o cliente.
2. Se faltarem dados, abre o seletor de documentos Android para escolher um ZIP.
3. O importador extrai os diretórios reconhecidos para o armazenamento privado
   do aplicativo.
4. O cliente de jogo usa esse mesmo diretório como raiz dos dados.

Mais detalhes: [Importação dos dados do GTA San Andreas](GAME-DATA-IMPORT.md).

## Por que submódulo

- Mantém a origem e o commit exato auditado.
- Permite atualizar a base de forma explícita e revisar cada mudança.
- Preserva os avisos de licença e os arquivos originais do upstream.
- Evita copiar silenciosamente centenas de arquivos de terceiros para a raiz
  do projeto.

## Obter o código

Clone o projeto incluindo o submódulo:

```bash
git clone --recurse-submodules https://github.com/contatomateus81-design/Nyx-Launcher.git
```

Se o projeto já estiver clonado:

```bash
git submodule update --init --recursive
```

## Dados proprietários do GTA SA

Os arquivos proprietários do GTA SA, APKs comerciais, dados de jogo, chaves e
credenciais não devem ser adicionados ao repositório nem aos artefatos públicos
do GitHub Actions. O usuário deve importar dados de uma cópia que esteja
autorizado a utilizar. A versão de referência da base é GTA SA Android 2.10.

A checagem do importador confirma a presença de arquivos essenciais, mas não
identifica criptograficamente a origem nem comprova sozinha a versão exata.

## Compatibilidade ainda pendente

O código upstream declara suporte a ARM64 e ARMv7. A compilação do APK não
comprova que o runtime inicia em todos os aparelhos.

A compatibilidade com SA-MP 0.3.7, open.mp, 0.3.DL e sistemas personalizados
precisa ser testada por protocolo e servidor. CLEO, ModLoader, AML, JPatch e
MonetLoader estão presentes na base, mas cada carregador e cada tipo de mod
precisam de testes reais. Não se deve afirmar compatibilidade universal antes
desses testes.

## Próximas validações de dispositivo

- Importar dados GTA SA Android 2.10 e confirmar que a verificação fica pronta.
- Abrir o cliente sem depender de outro launcher.
- Validar renderização, áudio, controles e ciclo de vida.
- Conectar a um servidor SA-MP de teste e confirmar chegada ao spawn.
- Testar reconexão, retorno ao launcher e carregadores de mods individualmente.
