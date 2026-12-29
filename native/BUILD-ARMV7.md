# Build nativo experimental do Nyx / GTA SA 2.00

Este checkpoint contém somente o projeto Nyx, scripts, patches e resultados estáticos. Não contém APK novo, bibliotecas upstream, motor ou dados do jogo. O binário nativo foi produzido localmente, mas não foi testado no Android.

Parta de um checkout autorizado de `cybersys/build69-gtasa2.0-remake` no commit `803d2c2e72c5c154a25da2190f95954e144148f8`. Aplique `native/build69-nyx.patch` e depois `native/build69-armv7-build.patch`; copie `native/nyx_profile.h` para a raiz do checkout. Use `python3 native/compile-armv7.py /caminho/do/checkout /caminho/android-ndk-r16b /caminho/saida` a partir deste kit. Requer Clang 19/LLD no host e o NDK r16b completo para sysroot, gnustl e libgcc.

Os protótipos não ligados à implementação ativa de rádio BASS e textdraw/snapshot não entram neste build. Os fontes originais continuam no checkout. O patch também não modifica o Social Club. Não há CLEO, MonetLoader nem ModLoader.

O resultado `libsamp.so` é ELF32 ARM; o link foi feito com `--no-undefined`, e os símbolos JNI de carregamento e configuração foram conferidos. Ainda falta o host Android para o motor compatível (ciclo de vida, superfície, entradas e callbacks), os dados autorizados e um teste de conexão até o spawn. O botão Jogar da interface anterior continua inalterado.
