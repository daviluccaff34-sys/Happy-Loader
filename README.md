# Happy-Loader

Ecossistema independente de mods para **Geometry Dash no Android**, com foco inicial nas versões **2.209 e 2.2091**.

O Happy-Loader não usa Geode como dependência nem como base.

## Componentes planejados

- **Happy-Loader Core:** núcleo nativo responsável pelo ciclo de vida dos mods.
- **Happy-Loader App:** aplicativo Android para instalar, ativar e configurar mods.
- **Happy Mods:** formato e catálogo de pacotes.
- **Happy SDK:** ferramentas e API para quem desenvolve mods.

## Etapa 1 — Core (em desenvolvimento)

Esta primeira etapa estabelece a biblioteca C++ e o registro de metadados dos mods. Ela ainda **não injeta código no Geometry Dash nem carrega módulos executáveis**. O mecanismo de integração com o jogo será desenvolvido separadamente, depois de definir e validar a abordagem técnica para cada versão.

### Requisitos

- CMake 3.16 ou superior
- Compilador C++ com suporte a C++17

### Compilar e executar os testes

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
```

## Estado

- [x] Estrutura inicial do Core em C++17
- [x] Registro e consulta de metadados de mods
- [x] Testes básicos do registro
- [ ] Formato oficial de pacote
- [ ] API/SDK para mods
- [ ] Integração nativa com o Geometry Dash Android

## Aviso

O projeto é independente e experimental. Compatibilidade real com o jogo só será declarada após testes específicos em cada versão.