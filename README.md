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


## Configuração da dependência XStream

O projeto utiliza o XStream 1.4.19 para salvar e recuperar os dados em XML.
O arquivo `.classpath` agora aponta para `lib/xstream-1.4.19.jar` (caminho relativo,
sem depender do diretório pessoal de quem desenvolveu). Coloque nessa pasta o JAR
`xstream-1.4.19.jar` antes de executar pelo Eclipse. O JAR não foi incluído neste
pacote porque não estava presente no ZIP original e este ambiente não conseguiu
baixá-lo.

## Correções aplicadas nesta revisão

- O sistema carrega `central.xml` antes de abrir a tela inicial.
- A inicialização normal deixou de cadastrar usuários de teste automaticamente.
- As consultas de usuário tratam identificadores nulos ou vazios.
- O cadastro central rejeita usuários nulos ou sem nome/e-mail.
- A atualização de usuário localiza o registro pelo e-mail e valida conflitos de nome.
- O login trata contas com senha nula sem lançar `NullPointerException`.
