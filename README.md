# Happy Loader

Happy Loader é um aplicativo Android independente que usa o Geode como mecanismo de carregamento de mods. Ele não é um mod .geode e sua interface não fica dentro do Geometry Dash.

## Arquitetura atual

- Happy Loader é o aplicativo separado de gerenciamento.
- O Geode Android Launcher precisa estar instalado.
- Geometry Dash continua sendo a instalação original da Play Store.
- O Happy importa pacotes .happy que usam a estrutura interna de um mod Geode (mod.json e biblioteca nativa compilada).
- Para instalar, o Happy copia o pacote para a pasta de mods do Geode e o grava com a extensão .geode.
- O botão de iniciar abre o Geode Launcher pelo link geode-launcher://main/launch; o próprio Geode inicia o jogo.

## Como conectar

1. Instale e abra o Geode Launcher ao menos uma vez.
2. Abra o Happy Loader.
3. Toque em Selecionar pasta de mods do Geode.
4. No seletor de arquivos, escolha o provedor Geode Launcher e selecione game/geode/mods.
5. Importe um pacote .happy compatível com Geode.
6. Toque em Iniciar Geometry Dash com Geode.

O Happy também guarda uma cópia privada dos pacotes importados para que possam ser instalados novamente.

## Formato .happy

O arquivo .happy é um pacote ZIP com o formato interno de mod do Geode:
- mod.json na raiz;
- biblioteca nativa .so compilada para Android ARM64;
- demais arquivos exigidos pelo próprio mod.

O Happy não converte código nativo entre APIs. O pacote precisa já ser compatível com a versão do Geode e do Geometry Dash instaladas. A extensão muda para .geode ao ser copiado para a pasta que o Geode lê.

## Compatibilidade

O aplicativo reconhece as variantes do Geode Launcher com os pacotes com.geode.launcher e com.geode.launcher.play. O Geode é responsável pela inicialização do jogo e pela compatibilidade binária do loader/mods. O Happy não promete compatibilidade com versões de jogo apenas por aceitar o arquivo.

## Componentes antigos

O Core C++ e o SDK .happy independentes, criados nas etapas anteriores, permanecem no repositório como código legado/experimental. O aplicativo Android atual não os usa para carregar o Geometry Dash. O carregamento de mods é delegado ao Geode.

## CI

O workflow Android compila o APK ARM64 do aplicativo Happy. A compilação do APK, por si só, não comprova que um mod específico funciona dentro do Geometry Dash; isso depende de teste com o Geode e o jogo correspondentes.
