# Integração Happy Loader + Geode

## Decisão de arquitetura

Happy Loader é um aplicativo Android separado. Ele não é um mod do Geode e não cria uma segunda implementação do runtime nativo do Geometry Dash. O Geode Android Launcher é a dependência responsável por carregar o jogo modificado.

## Fluxo

1. O Happy detecta uma instalação do Geode Launcher (variante padrão ou Google Play).
2. O usuário concede acesso persistente à pasta game/geode/mods usando o provedor de documentos do próprio Geode Launcher.
3. O usuário importa um arquivo .happy.
4. O Happy valida o ZIP sem extrair código: exige mod.json na raiz e pelo menos uma biblioteca .so.
5. O Happy guarda a cópia original em seu armazenamento privado e grava os mesmos bytes na pasta do Geode como <id>.geode.
6. Para iniciar o jogo, o Happy abre geode-launcher://main/launch direcionado ao pacote do Geode instalado.

## Por que usar o provedor do Geode

O launcher do Geode disponibiliza um DocumentsProvider com autoridade <applicationId>.user e uma árvore de arquivos que inclui game/geode/mods. Usar o seletor de documentos evita depender de caminhos privados de outro aplicativo ou de permissões de armazenamento irrestritas.

## Limites atuais

- A extensão .happy é um invólucro de distribuição: o conteúdo precisa obedecer ao formato de mod do Geode.
- O Happy instala e remove arquivos; ativar/desativar e resolver dependências de mods continua sendo responsabilidade do Geode.
- O app detecta o Geode Launcher e o Geometry Dash, mas a inicialização real deve ser testada no dispositivo.
- Mods nativos precisam ser compilados para Android ARM64 e para as versões de Geode/Geometry Dash que declaram suportar.
- O antigo runtime C++ próprio não participa mais do fluxo Android.

## Fontes técnicas

- Geode Android Launcher: https://github.com/geode-sdk/android-launcher
- Documentação do Geode: https://docs.geode-sdk.org/
