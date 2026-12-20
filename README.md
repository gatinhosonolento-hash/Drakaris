# Drakaris – Dragões (NeoForge 1.21.1)

Mod de dragões ao estilo Game of Thrones.

## Como jogar
- **Ovos de dragão** (Negro, Verde, Creme): clique com o botão direito num bloco para chocar um filhote já domado.
  Receita: ovo comum no centro, pó de blaze nos lados, nos cantos obsidiana (negro), esmeralda (verde) ou barra de ouro (creme).
- O filhote cresce sozinho em ~20 min. Dê **carne** (qualquer tipo, ou carne podre) para curar e acelerar o crescimento (+2 min por item).
- **Dragão adulto**: clique com a mão vazia para montar. Ele voa para onde você olha (W para avançar, S para recuar). Aperte **R** para cuspir fogo.
- Agache + clique direito: manda o dragão sentar/levantar.
- **Ovo Gerador de Dragão** (aba criativa): cria um dragão adulto selvagem; dê carne para domar (1/3 de chance por tentativa).
- Dragões domados atacam quem te ataca. Dropam Escamas de Dragão.

## Compilar o .jar
Precisa de JDK 21 e internet.

    ./gradlew build        (Windows: gradlew.bat build)

O arquivo sai em `build/libs/drakaris-1.0.0.jar`. Coloque na pasta `mods` do NeoForge 1.21.1.

Sem JDK local? Suba esta pasta num repositório do GitHub: a aba **Actions** compila e deixa o .jar para baixar em "Artifacts".

## Servidor dedicado
Para montar/voar no dragão, ative `allow-flight=true` no `server.properties`.

## Testar no desenvolvimento
    ./gradlew runClient
