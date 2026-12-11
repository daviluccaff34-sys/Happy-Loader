# Happy-Loader

Ecossistema independente de mods para **Geometry Dash no Android**, com foco inicial nas versões **2.209 e 2.2091**.

O Happy-Loader não usa Geode como dependência nem como base.

## Componentes planejados

- **Happy-Loader Core:** núcleo nativo responsável pelo ciclo de vida dos mods.
- **Happy-Loader App:** aplicativo Android para instalar, ativar e configurar mods.
- **Happy Mods:** formato e catálogo de pacotes `.happy`.
- **Happy SDK:** ferramentas e API para quem desenvolve mods.

## Etapa 1 — Core (fundação inicial)

A primeira etapa estabelece a biblioteca C++17 e o registro de metadados dos mods. Ela ainda **não injeta código no Geometry Dash nem carrega módulos executáveis**. A integração com o jogo será desenvolvida separadamente, depois de definir e validar a abordagem técnica para cada versão.

## Etapa 2 — Happy Mod Format

O formato `.happy` versão 1 está especificado em [docs/HAPPY_FORMAT.md](docs/HAPPY_FORMAT.md).

- Um arquivo `.happy` é um pacote ZIP.
- O pacote contém `manifest.json` na raiz.
- O manifesto identifica o mod, versões do jogo, plataforma, arquitetura e caminho da biblioteca compilada.
- A primeira arquitetura Android definida é ARM64 (`arm64-v8a`).
- Exemplo de manifesto: [examples/minimal/manifest.json](examples/minimal/manifest.json).

A especificação define o pacote e suas regras de validação; ainda não existe um empacotador ou leitor ZIP implementado no Core.

## Requisitos atuais para compilar o Core

- CMake 3.16 ou superior
- Compilador C++ com suporte a C++17

```sh
cmake -S . -B build
cmake --build build
ctest --test-dir build --output-on-failure
```

## Estrutura

```text
core/
  include/happy/core/   # API pública do Core
  src/                  # Implementação
tests/                  # Testes automatizados
docs/                   # Especificações
examples/               # Exemplos de pacotes
```

## Etapa 3 — Validação do manifesto (base do leitor)\n\nO Core agora possui `HappyManifest` e `validate_manifest()`. A função valida a versão do formato, ID, campos obrigatórios, plataforma, arquitetura ARM64, versão exata do jogo, caminho seguro da biblioteca, presença da biblioteca na lista de arquivos e IDs das dependências. Ela recebe o manifesto já convertido para a estrutura C++ e a lista de caminhos encontrados no pacote. **Ainda não abre o ZIP nem interpreta `manifest.json` diretamente**; essa parte será implementada em seguida.\n\nOs testes da validação foram adicionados ao CMake, mas ainda precisam ser executados.\n\n## Estado

- [x] Estrutura inicial do Core em C++17
- [x] Registro e consulta de metadados de mods
- [x] Testes básicos do registro
- [x] Especificação do formato .happy v1
- [x] Manifesto de exemplo
- [x] Validador C++ dos campos do manifesto e dos caminhos declarados (recebe dados já decodificados)\n- [ ] Leitor ZIP e decodificador JSON para abrir arquivos .happy diretamente
- [ ] Empacotador de mods
- [ ] API/SDK para mods
- [ ] Integração nativa com o Geometry Dash Android

## Aviso

O projeto é independente e experimental. Compatibilidade real com o jogo só será declarada após testes específicos em cada versão.
