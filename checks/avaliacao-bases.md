# Checkpoint — cliente integrado do Nyx

Nenhum novo APK gerado. O APK 0.4.0 anterior não contém `lib/`. Verificações do kit atual: 9 de perfil Java, 65 de Java/UDP local e 9 de perfil C++; não demonstram jogo.

- CyberSys/build69-gtasa2.0-remake, `803d2c2e72c5c154a25da2190f95954e144148f8`: mira 2.00, ARMv7 no Application.mk, NDK legado com gnustl; não inclui o host Android Java completo, nem foi encontrada licença do projeto. O delta Nyx reaplica ao checkout original (`git apply --check`). APK de exemplo não tratado como fonte.
- kuzia15/SAMP-Mobile: `main` é documentação. `GTA-2.10` (`c67c8bd`) e `GTA-2.11` (`0a805d4`) são os dois branches com código. O segundo carrega `Game` + `samp`, tem filtro ARM64 e compileSdk 36. O Gradle 8.13 iniciou e chegou à configuração do app, mas não instalou o NDK 26.2.11394342: licença do SDK não aceita no diretório de teste. Nenhum APK de saída. Os READMEs declaram uso educacional e de pesquisa; não foi confirmada licença de redistribuição.
- shadergz/sampdroid (`0ccde10`) mira 2.00 e se descreve como plugin; criação de jogador multiplayer e sistemas do jogo aparecem como pendências.
- SA-MP-Android/App (`5afeecb`) traz README, imagens e referências a releases, mas não oferece o fonte do cliente no branch principal.

Aceitação: APK do Nyx com cliente integrado, motor e dados de uso autorizado e versão binária compatível; instalar num Android da ABI alvo e entrar em servidor de teste até o spawn, com Unity desinstalado. Sem entrega de substituto só visual. Loader de mods é etapa posterior ao primeiro spawn.
