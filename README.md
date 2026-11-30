# Projeto Jogo da Forca

Este repositório tem como principal objetivo desenvolver habilidades relacionadas ao paradigma de **Programação Orientada a Objetos (POO)** por meio da implementação de um jogo da forca multiplataforma, desenvolvido para desktop.

O projeto busca proporcionar uma experiência dinâmica e interativa, permitindo partidas com **1 ou 2 jogadores**, compartilhando a mesma sessão de jogo.

## Diferenciais

O sistema propõe-se a ser mais do que um simples jogo de adivinhação de palavras. A proposta também contempla um caráter educativo, com a apresentação, ao final de cada partida, do significado da palavra utilizada, de como empregá-la e de exemplos de uso em diferentes contextos.

Além disso, pretende-se implementar animações dinâmicas no cenário da partida, de modo que cada erro cometido pelo jogador provoque uma reação visual no ambiente do jogo, tornando a experiência mais interativa e envolvente.

## Tecnologias

- **Plataforma:** Desktop;
- **Controle de versão:** Git;
- **Hospedagem e colaboração:** GitHub;
- **Back-end e Swing:** Java com Swing;
- **Persistência de dados:** arquivos CSV.

## Equipe de Desenvolvimento

- [Matheus Brito](https://github.com/Matheus-SBrito)
- [Henrique Gabriel](https://github.com/Henrique-06)
- [Victor Kauã](https://github.com/vkaua2007-source)

### Metodologia de Desenvolvimento e Organização

A metodologia de trabalho adotada pela equipe baseia-se em uma **adaptação simplificada do Scrum**, com o objetivo de organizar as atividades, acompanhar o progresso e promover a colaboração entre os integrantes.

Nos finais de semana, os integrantes da equipe, com a participação de pelo menos dois membros, realizarão reuniões para definir o escopo de tarefas a serem executadas durante cada sprint. Cada sprint terá duração prevista de seis dias, período destinado à conclusão das atividades estabelecidas no planejamento.

Durante a sprint, também serão realizadas reuniões diárias para acompanhar o progresso do projeto, identificar possíveis impedimentos e manter todos os integrantes informados sobre o andamento das atividades e a participação de cada membro na execução das tarefas.

A equipe estabeleceu uma carga horária mínima de **duas horas semanais por integrante**, dedicada individualmente ao desenvolvimento do projeto.

Para facilitar o trabalho colaborativo e evitar conflitos durante o desenvolvimento, será utilizado o **Git**, integrado ao **GitHub**, como ferramenta de controle de versão. Essa combinação permitirá o gerenciamento do código-fonte, o acompanhamento das alterações e a integração das contribuições de todos os integrantes da equipe.


## Fluxos Básicos do Jogo

**Fluxos de Processos básicos das funcionalidades do sistema:**

<img src="./documents/Fluxo de Funcionalidades.png" alt="Fluxo de Funcionalidades">

**Ordenação dos protótipos das telas do sistema:**

<img src="./documents/Fluxo de Telas.png" alt="Prótotipos das Telas">


## Como executar em outro computador

**Requisitos:** Java (JDK) 11 ou superior instalado (`java -version` e `javac -version` devem funcionar) e o arquivo `xstream-1.4.19.jar` dentro da pasta `lib/`
([download](https://repo1.maven.org/maven2/com/thoughtworks/xstream/xstream/1.4.19/xstream-1.4.19.jar)). Nenhum outro JAR é necessário.

**Pelo executável (recomendado):**
1. Coloque o `xstream-1.4.19.jar` em `lib/`.
2. Windows: dê dois cliques em `gerar_jar.bat`. Linux/macOS: `./gerar_jar.sh`. Isso gera o `Forca.jar`.
3. Execute com `executar.bat` / `./executar.sh` (ou `java -jar Forca.jar`).
Para repassar a alguém, envie a pasta com `Forca.jar` e a pasta `lib/` juntas.

**Pelo Eclipse:** importe o projeto (File > Import > Existing Projects). O `.classpath` usa o caminho relativo `lib/xstream-1.4.19.jar`; basta o JAR estar nessa pasta.

**Observações:**
- Os dados ficam em `central.xml`, na pasta de onde o programa é executado. Cada computador tem o seu; para levar os dados, copie esse arquivo junto.
- O e-mail de recuperação de senha só é enviado de verdade se existir `config_email.properties` (servidor SMTP); sem ele, o envio é simulado e registrado em `emails_enviados.log`.
- A fonte Comic Sans MS pode não existir em macOS/Linux; o Java usa uma fonte alternativa (só muda a aparência).

## Correções aplicadas nesta revisão

- O sistema carrega `central.xml` antes de abrir a tela inicial.
- A inicialização normal deixou de cadastrar usuários de teste automaticamente.
- As consultas de usuário tratam identificadores nulos ou vazios.
- O cadastro central rejeita usuários nulos ou sem nome/e-mail.
- A atualização de usuário localiza o registro pelo e-mail e valida conflitos de nome.
- O login trata contas com senha nula sem lançar `NullPointerException`.

## Telas adicionadas (requisitos 12, 13, 14 e 15)

- **Detalhar / Editar Jogador (ADM):** em *Listar Jogadores*, o administrador seleciona (ou dá duplo clique em) um jogador para editar login, e-mail e senha, ou inativar/reativar a conta. O login de uma conta inativa pode ser reutilizado em novo cadastro; partidas, histórico e ranques são preservados.
- **Enviar Avisos (ADM):** título, mensagem e destinatário (todos ou um jogador), com histórico de envios, status e data de visualização.
- **Meus Avisos (jogador):** lista os avisos destinados ao jogador; os não lidos aparecem como NOVO e o menu mostra a quantidade.
- **Dashboard de Letras:** tabela e gráfico com a quantidade/taxa de palpites por letra e se estava presente ou ausente na palavra.
- O botão "X" das telas internas volta ao menu (não encerra mais o programa).
- **Relatório de Palavras (ADM):** palavras mais acertadas e mais erradas, com exportação em PDF (gerado com a API nativa do Java, sem biblioteca externa).
- **Exportar Planilha (ADM):** gera `jogadores.xls` com login, e-mail, situação e pontos (solo, competitivo e total). Formato Excel 2003 XML, aberto pelo Excel e pelo LibreOffice.
- A tela *Configurações*, que não tinha função, foi removida.
- **Histórico de partidas (requisito 11):** o administrador vê todas as partidas e usa os filtros de data e de jogador; o jogador comum vê apenas o próprio histórico (sem o filtro por jogador).
