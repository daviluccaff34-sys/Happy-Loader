# Happy Mod Loader — Etapa 10

O HappyModLoader é o coordenador de pacotes do Core. Ele usa open_happy_package() para validar um .happy, registra os metadados no HappyRuntime e controla a ativação respeitando dependências.

## API

- load_package(path, game_version, error): valida e registra um pacote.
- enable_mod(id, error): ativa o estado do mod somente se todas as dependências estiverem carregadas e ativadas.
- disable_mod(id, error): impede desativar uma dependência enquanto outro mod dependente estiver ativo.
- find_package(id) e loaded_mods(): consultam os pacotes carregados.

## Limite importante desta etapa

“Carregar pacote” significa ler e validar o arquivo .happy e registrar seus metadados. Não significa extrair ou executar o .so. A ativação ainda altera apenas o estado do HappyRuntime. Extração para diretório privado, carregamento nativo (dlopen), chamada de happy_mod_init()/happy_mod_shutdown() e integração com Geometry Dash ficam para etapas posteriores.

Os testes usam uma biblioteca fictícia de texto como placeholder; ela não é executável.
