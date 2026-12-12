# Happy-Loader

Ecossistema independente de mods para **Geometry Dash no Android**, com foco inicial nas versões **2.209 e 2.2091**.

O Happy-Loader não usa Geode como dependência nem como base.

## Componentes planejados

- **Happy-Loader Core:** núcleo nativo responsável pelo ciclo de vida dos mods.
- **Happy-Loader App:** aplicativo Android para instalar, ativar e configurar mods.
- **Happy Mods:** formato e catálogo de pacotes `.happy`.
- **Happy SDK:** ferramentas e API para quem desenvolve mods.

## Etapa 1 — Core

A fundação C++17 inclui o registro e a consulta de metadados dos mods. Ela ainda **não injeta código no Geometry Dash nem carrega módulos executáveis**.

## Etapa 2 — Happy Mod Format

O formato `.happy` v1 é um arquivo ZIP com `manifest.json` na raiz e biblioteca nativa compilada. A primeira arquitetura definida é Android ARM64 (`arm64-v8a`). A especificação está em [docs/HAPPY_FORMAT.md](docs/HAPPY_FORMAT.md), com exemplo em [examples/minimal/manifest.json](examples/minimal/manifest.json).

## Etapa 3 — Validação do manifesto

O Core valida campos obrigatórios, ID, versão do formato, plataforma, arquitetura, versão exata do jogo, caminho seguro da biblioteca, presença da biblioteca no pacote e IDs das dependências.

## Etapa 4 — Leitor de pacotes

A API `open_happy_package()` abre o ZIP, lê o manifesto JSON, rejeita caminhos inseguros, entradas criptografadas ou não suportadas e verifica a biblioteca declarada e a versão do jogo. O leitor não extrai nem executa a biblioteca.

## Etapa 5 — Happy Packager

A ferramenta `tools/happy_packager.py` monta um arquivo `.happy` a partir de uma pasta com `manifest.json`, biblioteca compilada e arquivos opcionais.

Requisitos: Python 3.9 ou superior. Não precisa instalar bibliotecas Python extras.

~~~sh
python3 tools/happy_packager.py MyMod -o MyMod.happy
python3 -m unittest discover -s tests -p 'test_packager.py'
~~~

O empacotador valida os metadados, exige a biblioteca Android ARM64 indicada no manifesto, rejeita caminhos inseguros e links simbólicos, cria o ZIP e confere sua integridade. Ele **não compila** a biblioteca nativa: o arquivo `.so` precisa ser compilado separadamente.

Guia: [docs/HAPPY_PACKAGER.md](docs/HAPPY_PACKAGER.md).

## Compilação do Core

Requisitos: CMake 3.16+, compilador C++17 e internet na primeira configuração para baixar miniz e nlohmann/json.

~~~sh
cmake -S . -B build
cmake --build build
ctest --test-dir build --output-on-failure
~~~

## Estado

- [x] Core C++17 e registro de mods
- [x] Especificação do formato .happy v1
- [x] Manifesto de exemplo
- [x] Validador de manifesto
- [x] Leitor ZIP + parser JSON de manifesto
- [x] Teste de leitura de pacote ZIP
- [x] Ferramenta de empacotamento .happy
- [x] Testes unitários do empacotador adicionados
- [ ] Empacotador e leitor testados em Android/Termux
- [x] Extração segura para instalação
- [x] API/SDK para mods
- [ ] Integração nativa com Geometry Dash Android

## Aviso

O projeto é independente e experimental. Compatibilidade real com o jogo só será declarada após testes específicos em cada versão. Os testes adicionados precisam ser executados em um ambiente de compilação.

## Etapa 6 — Happy SDK

O Happy SDK v1 define uma interface C ABI para mods nativos independentes. O cabeçalho `sdk/include/happy/sdk.h` define os pontos de entrada `happy_mod_init()` e `happy_mod_shutdown()`, além de uma API inicial de log e consulta da versão do jogo.

Exemplo: `sdk/examples/hello_mod`. Guia: [docs/HAPPY_SDK.md](docs/HAPPY_SDK.md).

O exemplo exige Android NDK, CMake e ABI `arm64-v8a`. Depois de compilar, o empacotador da Etapa 5 gera o pacote `.happy`.

**Estado:** interface e exemplo adicionados. O runtime atual ainda não carrega nem executa bibliotecas de mods; a integração real e os testes com Geometry Dash ainda não foram feitos.

## Etapa 7 — Happy Runtime e sistema obrigatório de eventos

O Core agora inclui `HappyRuntime` para registrar mods e controlar seus estados em memória, além de `HappyEventBus`, o barramento obrigatório de eventos.

Eventos nativos:
- `mod.registered` — payload: ID do mod.
- `mod.enabled` — payload: ID do mod.
- `mod.disabled` — payload: ID do mod.

O barramento permite assinar, cancelar assinatura e emitir eventos. Um listener com erro não impede os demais listeners de receberem o evento. Guia: [docs/HAPPY_RUNTIME.md](docs/HAPPY_RUNTIME.md).

**Limite desta etapa:** ativar um mod altera apenas o estado mantido pelo Core. Ainda não extrai pacotes, carrega bibliotecas `.so`, executa código de mods nem se integra ao Geometry Dash. O barramento C++ ainda não está exposto no ABI C do SDK.

## Etapa 8 — Happy SDK Events

O SDK agora define `HappyEventApi` no ABI C, com funções para assinar eventos, cancelar assinaturas e emitir eventos. O exemplo `hello_mod` demonstra a assinatura de `mod.enabled` e cancela a assinatura no encerramento. Guia: [docs/HAPPY_SDK.md](docs/HAPPY_SDK.md).

**Limite desta etapa:** o contrato C ABI está definido, mas ainda falta o adaptador que conecta `HappyApi.events` ao barramento C++ do Core. Portanto, mods ainda não recebem eventos dentro do Geometry Dash. O carregamento e a execução de bibliotecas também não estão implementados.

## Etapa 9 — Happy SDK Runtime Bridge

O Core agora inclui `HappySdkBridge`, que fornece a tabela `HappyApi` e conecta `HappyEventApi` ao `HappyEventBus`. O teste `happy_sdk_bridge_tests` cobre assinatura, emissão, cancelamento e entradas inválidas. Guia: [docs/HAPPY_SDK_BRIDGE.md](docs/HAPPY_SDK_BRIDGE.md).

**Limites:** o adaptador suporta uma instância ativa de runtime por processo. Ele ainda não carrega bibliotecas `.so`, abre pacotes `.happy`, chama `happy_mod_init()` automaticamente nem se integra ao Geometry Dash.

## Planejamento Android futuro

- [ ] Criar o aplicativo Android do Happy-Loader.
- [ ] Criar `GeometryDashActivity.kt` na etapa do APK, como componente de integração com a atividade/tela do Geometry Dash.
- [ ] Integrar o app Android ao Core e ao sistema de eventos.

## Etapa 10 — Happy Mod Loader Engine

O `HappyModLoader` coordena a leitura e o registro de pacotes `.happy`, consulta os pacotes carregados e controla ativação/desativação com verificação de dependências. O teste `happy_mod_loader_tests` cobre dependências, ordem de ativação e proteção contra desativar uma dependência em uso. Guia: [docs/HAPPY_MOD_LOADER.md](docs/HAPPY_MOD_LOADER.md).

**Limite desta etapa:** o engine valida o pacote e registra metadados; ainda não extrai nem executa bibliotecas `.so`. Os testes usam uma biblioteca placeholder, não código executável. O carregamento nativo, o ciclo real de `happy_mod_init()`/`happy_mod_shutdown()` e a integração com Geometry Dash ainda não foram implementados.

## Etapa 11 — Extração segura de pacotes

O Core agora inclui `extract_happy_package()`, que extrai um pacote previamente validado para um diretório privado indicado pelo aplicativo e retorna o caminho da biblioteca declarada. A extração rejeita caminhos inseguros, links simbólicos nos diretórios criados, destinos preexistentes e pacotes acima dos limites definidos. O teste `happy_package_extractor_tests` cobre a extração e a proteção contra sobrescrita. Guia: [docs/HAPPY_PACKAGE_EXTRACTOR.md](docs/HAPPY_PACKAGE_EXTRACTOR.md).

**Limite desta etapa:** os arquivos são apenas extraídos; o `.so` ainda não é carregado nem executado. O app Android deverá fornecer uma pasta interna privada (por exemplo, sob `filesDir`). Os testes e a compilação ainda precisam ser executados.


## Etapa 12 — Happy Native Module Loader

O Core agora inclui HappyNativeModule, que abre uma biblioteca nativa já extraída, procura os pontos de entrada happy_mod_init() e happy_mod_shutdown(), chama a inicialização e encerra o módulo antes de fechar a biblioteca. O carregador usa dlopen/dlsym no Android, Linux e plataformas Apple. O teste nativo cria uma pequena biblioteca compartilhada de teste e verifica o carregamento e o ciclo de vida no computador de desenvolvimento. Guia: [docs/HAPPY_NATIVE_MODULE.md](docs/HAPPY_NATIVE_MODULE.md).

**Limites importantes:** isso ainda não integra o Happy ao Geometry Dash nem injeta hooks no jogo. O app Android ainda precisa coordenar validação, extração, SDK bridge e o ciclo de vida dos módulos. Código nativo de mods é executado com as permissões do aplicativo: carregue apenas mods de fontes confiáveis e sempre a partir do armazenamento interno privado. A compilação e os testes ainda não foram executados nesta etapa.


## Etapa 13 — Integração do ciclo de vida nativo

O HappyModLoader agora possui um modo nativo integrado, ativado pelo construtor que recebe HappyRuntime, HappySdkBridge e o diretório interno privado dos mods. Nesse modo, enable_mod() verifica dependências, extrai o .happy, carrega a biblioteca, chama happy_mod_init() e só então marca o mod como ativo. disable_mod() verifica dependências, emite o evento de desativação, chama happy_mod_shutdown(), fecha a biblioteca e remove os arquivos extraídos. O construtor antigo continua disponível em modo de metadados, sem executar código nativo.

O teste happy_native_lifecycle_tests foi adicionado para verificar o fluxo completo no host de desenvolvimento, incluindo criação do pacote, extração, carregamento e desativação. Guia: [docs/HAPPY_MOD_LOADER.md](docs/HAPPY_MOD_LOADER.md).

**Limites:** o app precisa fornecer um diretório realmente privado e manter HappyRuntime e HappySdkBridge vivos até o loader ser destruído. Mods executam código nativo com as permissões do app; use apenas pacotes confiáveis. Isso ainda não integra nem injeta código no Geometry Dash. A compilação e os testes ainda não foram executados.


## Stage 14 — Happy Android Host

Added the first Android host foundation under `android/`:
- Gradle Android application module configured for API 35 and ARM64.
- JNI shared library target `happy_android_host`, connected to `happy_core`.
- Kotlin `HappyHost` wrapper for initialization, loading `.happy` packages,
  enabling mods and disabling mods.
- Extracted mod files are directed to the app-private `filesDir/happy-mods`.
- Documentation: `docs/HAPPY_ANDROID_HOST.md`.

This is not yet the Geometry Dash APK or an in-game integration. No Activity,
launcher UI, game injection or hooks were added. Android compilation and runtime
testing have not yet been performed.


## Stage 15 — GitHub Actions CI

Added `.github/workflows/ci.yml` with two jobs:
- Linux CMake build and CTest suite.
- Android ARM64 debug APK build using Java 17, Gradle 8.9, Android API 35 and NDK 27.2.12479018.

The Android APK is uploaded as the `happy-loader-android-arm64-debug` workflow artifact.
See `docs/HAPPY_CI.md` for instructions. The workflow has been committed, but
its first run still needs to complete before build/test success can be claimed.
