# Happy Package Extractor — Etapa 11

A extração recebe um HappyPackage já validado e grava seus arquivos sob um diretório privado fornecido pelo aplicativo.

## API

extract_happy_package(package, private_mods_directory, &library_path, &error)

- Rejeita caminhos absolutos, traversal, barras invertidas e entradas não suportadas.
- Rejeita destinos já existentes e componentes de caminho que sejam links simbólicos.
- Limita o pacote a 2.048 entradas, 64 MiB por arquivo e 256 MiB no total.
- Remove a pasta do mod se ocorrer uma falha.
- Retorna o caminho extraído da biblioteca declarada no manifesto.

O aplicativo Android deve passar um diretório privado de sua própria área interna (por exemplo, um diretório sob filesDir). Não use pastas compartilhadas como destino.

## Limites

Esta etapa somente extrai os arquivos. Ela não chama dlopen, não executa a biblioteca e não integra o loader ao Geometry Dash. O teste usa um arquivo de texto fictício como .so; ele não é uma biblioteca nativa real.
