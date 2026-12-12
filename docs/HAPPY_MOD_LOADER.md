# Happy Mod Loader — Etapas 10 e 13

O HappyModLoader coordena validação, registro, extração e ciclo de vida dos pacotes .happy.

## Construção

- HappyModLoader(runtime): modo de metadados, útil para ferramentas e testes sem executar código nativo.
- HappyModLoader(runtime, bridge, private_mods_directory): modo nativo integrado. O diretório informado deve ser armazenamento interno privado do aplicativo.

## Fluxo de pacote e ativação

1. load_package(path, game_version, error) abre e valida o .happy e registra os metadados.
2. enable_mod(id, error) verifica dependências.
3. No modo nativo, o pacote é extraído para private_mods_directory/<mod-id>.
4. HappyNativeModule abre a biblioteca extraída e chama happy_mod_init(bridge.api()).
5. O runtime marca o mod como ativo somente se a inicialização nativa retornar sucesso.
6. disable_mod(id, error) verifica dependências, emite mod.disabled, chama happy_mod_shutdown(), fecha a biblioteca e remove os arquivos extraídos.

O modo de metadados preserva o comportamento das etapas anteriores e não executa bibliotecas.

## Vida útil

O HappySdkBridge e o HappyRuntime precisam continuar vivos enquanto o HappyModLoader existir e enquanto qualquer módulo estiver ativo. Destrua o loader antes do bridge e do runtime. O loader encerra os módulos nativos ao ser destruído.

## Segurança e limites

Mods nativos executam código com as permissões do aplicativo. O modo nativo deve ser usado somente com pacotes confiáveis e com um diretório interno privado. O carregador não injeta código no Geometry Dash, não descobre funções internas do jogo e não fornece hooks específicos do jogo.

O teste happy_native_lifecycle_tests cria um .happy contendo a biblioteca de teste compilada, extrai o pacote, carrega o módulo e verifica ativação/desativação no host de desenvolvimento. Isso não comprova compatibilidade com Geometry Dash nem substitui testes no Android.

Consulte também [HAPPY_NATIVE_MODULE.md](HAPPY_NATIVE_MODULE.md) e [HAPPY_PACKAGE_EXTRACTOR.md](HAPPY_PACKAGE_EXTRACTOR.md).
