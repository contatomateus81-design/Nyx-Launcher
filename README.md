# Nyx Launcher 0.4.0 — pré-alfa

**Não é jogável.** Este pacote contém o app Android `com.nyxlauncher.app` e um patch local para avaliar o Build 69 com GTA SA 2.00. O app salva domínio/IP, porta e nickname, consulta o status SA-MP por UDP e não abre outro launcher. A consulta não inicia sessão. O botão Jogar fica desativado enquanto não houver host de jogo integrado. Sem mods nesta etapa.

## Conteúdo e verificações

- `app/`: projeto Android (JDK 17 / Android SDK 35 / Gradle 8.9). `gradle :app:assembleDebug` compila a interface, não um cliente jogável.
- `native/build69-nyx.patch`: delta para o upstream `https://github.com/cybersys/build69-gtasa2.0-remake`, commit `803d2c2e72c5c154a25da2190f95954e144148f8`. Corrige a capitalização dos caminhos do RakNet no Linux, troca o servidor/nickname fixos por um perfil validado e não chama o patch do Social Club. Nenhuma biblioteca nativa é incluída.
- `checks/run.sh`: testes locais com JDK 17 e compilador C++14. Incluem consulta e timeout UDP contra um socket local, não uma sessão de jogo.

## Aplicar o delta localmente

Em um checkout limpo do commit indicado, e tendo autorização para usar a base, ajuste `KIT` para o caminho absoluto da pasta extraída:

```sh
KIT=/caminho/absoluto/NyxBuild69-prealpha
cd /caminho/do/build69-gtasa2.0-remake
git checkout --detach 803d2c2e72c5c154a25da2190f95954e144148f8
git apply --check "$KIT/native/build69-nyx.patch"
git apply "$KIT/native/build69-nyx.patch"
cp "$KIT/native/nyx_profile.h" .
```

O upstream usa `ndk-build`, `armeabi-v7a`, `gnustl_static` e aponta para NDK r16b. O APK de exemplo tem bibliotecas ELF32 ARM; isso não funciona em aparelhos exclusivamente 64 bits. O build NDK não foi executado. O nome de versão 2.00 não prova que duas variantes têm o mesmo binário: os endereços nativos fixos precisam corresponder à edição e à arquitetura efetivamente testadas.

## O que falta para um app próprio jogável

1. Obter um runtime e bibliotecas de uso autorizado e identificar a revisão binária compatível. Não foi encontrado arquivo de licença no upstream. Este ZIP não inclui seu APK, bibliotecas ou dados do GTA.
2. Implementar o host Android no processo do Nyx: superfície gráfica, ciclo de vida, áudio, armazenamento e callbacks JNI. A base tem C++ para a ponte JNI, mas não tem projeto Android-fonte completo para o host. Detectar `com.rockstargames.gtasa` não disponibiliza o motor de outro app no processo do Nyx.
3. No host, carregar o motor compatível antes de `libsamp` e chamar `Build69Profile.configureLoadedClient()` depois de carregar a biblioteca e antes da primeira tentativa de conectar. O método foi preparado, mas ainda não é acionado pela interface. O suporte a senha foi deixado fora desta etapa.
4. Testar em um Android com suporte a ARM de 32 bits: abrir o Nyx com Unity desinstalado, conectar a um servidor de testes, chegar ao spawn e validar controles, reconexão e retorno ao launcher. Só depois liberar Jogar.
