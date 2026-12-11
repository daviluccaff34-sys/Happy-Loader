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

O formato `.happy` v1 é um arquivo ZIP com `manifest.json` na raiz e biblioteca nativa compilada. A primeira arquitetura definida é Android ARM64 (`arm64-v8a`). A especificação completa está em [docs/HAPPY_FORMAT.md](docs/HAPPY_FORMAT.md), com exemplo em [examples/minimal/manifest.json](examples/minimal/manifest.json).

## Etapa 3 — Validação do manifesto

O Core valida campos obrigatórios, ID, versão do formato, plataforma, arquitetura, versão exata do jogo, caminho seguro da biblioteca, presença da biblioteca no pacote e IDs das dependências.

## Etapa 4 — Leitor de pacotes

A API `open_happy_package()` agora:
- abre um arquivo `.happy` como ZIP;
- procura o `manifest.json` na raiz;
- rejeita caminhos inseguros e manifesto duplicado;
- limita o manifesto a 1 MiB;
- interpreta o JSON;
- verifica a biblioteca declarada e a versão instalada do jogo;
- devolve os metadados e a lista de arquivos encontrados.

O leitor **não extrai arquivos nem executa/carrega a biblioteca**. Isso mantém a leitura separada da futura etapa de instalação e integração com o jogo.

## Compilação

Requisitos: CMake 3.16+, compilador C++17 e acesso à internet na primeira configuração para baixar miniz e nlohmann/json.

```sh
cmake -S . -B build
cmake --build build
ctest --test-dir build --output-on-failure
```

## Estrutura

```text
core/include/happy/core/   # API pública
core/src/                  # implementação
tests/                     # testes automatizados
docs/                      # especificações
examples/                  # exemplos de manifesto
```

## Estado

- [x] Core C++17 e registro de mods
- [x] Especificação do formato .happy v1
- [x] Manifesto de exemplo
- [x] Validador de manifesto
- [x] Leitor ZIP + parser JSON de manifesto
- [x] Teste de leitura de pacote ZIP
- [ ] Empacotador de mods
- [ ] Extração segura para instalação
- [ ] API/SDK para mods
- [ ] Integração nativa com Geometry Dash Android

## Aviso

O projeto é independente e experimental. Compatibilidade real com o jogo só será declarada após testes específicos em cada versão. Os testes adicionados ainda precisam ser executados em um ambiente de compilação.
