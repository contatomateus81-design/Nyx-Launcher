# Importação da base SA-MP Mobile

A base escolhida para a migração do motor Android é mantida como submódulo Git em
`vendor/samp-mobile`, fixado no commit:

`9efbebbe5474b793ce66ebb82dab6547dfe1ab95`

Repositório upstream: https://github.com/siwode1/samp-mobile

## Por que submódulo nesta etapa

- Mantém a origem e o commit exato auditado, sem copiar silenciosamente centenas de arquivos.
- Permite atualizar a base de forma explícita e revisar cada mudança.
- Preserva os avisos de licença e os arquivos originais do upstream.
- Mantém o código atual da Nyx intacto enquanto a integração é feita por etapas.

## Obter o código

Clone o projeto incluindo o submódulo:

```bash
git clone --recurse-submodules https://github.com/contatomateus81-design/Nyx-Launcher.git
```

Se o projeto já estiver clonado:

```bash
git submodule update --init --recursive
```

## Estado e limitações

Este commit registra a dependência-fonte; não conecta ainda o módulo ao Gradle
da Nyx, não substitui a tela atual e não produz um APK jogável. A integração
seguinte precisa adaptar applicationId, manifesto, ciclo de vida, superfície,
JNI e fluxo de perfil/servidor, preservando os carregadores nativos.

Os arquivos proprietários do GTA SA, APKs comerciais, dados de jogo, chaves e
credenciais não devem ser adicionados ao repositório. O uso local depende de
arquivos de jogo que o usuário esteja autorizado a utilizar.

## Compatibilidade a validar

A referência inicial é GTA SA Android 2.10 e as ABIs ARM64/ARMv7 declaradas
pelo upstream. A compatibilidade com SA-MP 0.3.7 e open.mp precisa ser testada
na integração; 0.3.DL e sistemas específicos de servidores permanecem pendentes
de investigação e validação. CLEO, ModLoader, AML e MonetLoader também precisam
de testes reais no dispositivo e não devem ser tratados como universalmente
compatíveis apenas por estarem presentes na base.
