# Gestão de Estúdio de Tatuagem

Projeto Java Swing/Maven para NetBeans, adaptado do CRUD didático:
https://github.com/gregoryconor-lang/poo_locadora
Referência analisada: commit 22caf98c422d1d69fc546ab4c549516de7c44256.
Autoria da referência: Gregory e colaboradores indicados no repositório.
A adaptação mantém a separação conexao / model.bean / model.dao / views.

## Adaptação para o domínio

| Referência | Projeto de tatuagem |
| --- | --- |
| Cliente e ClienteDAO | Clientes e ClientesDAO, com e-mail no lugar de CPF |
| Filme e FilmeDAO | Tatuadores e TatuadoresDAO, com nome, especialidade e comissão |
| Genero e GeneroDAO | EstilosArte e EstilosArteDAO, com CRUD completo |
| TelaCliente e TelaFilme | TelaClientes e TelaTatuadores |
| Associação filme/gênero | Não copiada artificialmente: os estilos se vinculam aos agendamentos, conforme o SQL original |
| TelaPrincipal | Menus Clientes, Tatuadores, Estilos de arte, Agendamentos, diagnóstico e Sair |

Agendamentos e AgendamentosDAO foram acrescentados para cobrir as tabelas do seu projeto.
A comissão é tratada como percentual entre 0 e 100 (regra adotada para este projeto).

## Abrir e executar

1. No NetBeans, abra esta pasta como projeto Maven (contém pom.xml).
2. Use JDK 21 ou superior. O projeto gera bytecode Java 21.
3. O banco original está em banco/script_tatuagem.sql. Se já foi importado, não precisa executar novamente.
4. Copie db.properties.example para db.properties e ajuste a senha local.
5. Execute o projeto (F6). A classe principal é views.TelaPrincipal.
6. Use Arquivo > Testar conexão com o banco. O diagnóstico verifica todas as tabelas e colunas sem modificar dados.

Sem db.properties, são usados os valores do código inicial: localhost:3306, banco Tatuagem, usuário root e senha root.
Você também pode definir TATTOO_DB_URL, TATTOO_DB_USER e TATTOO_DB_PASSWORD, que têm prioridade.
Para escolher um arquivo fora da pasta do projeto, use -Dtattoo.config=caminho/db.properties nas opções da JVM.
Não publique db.properties com credenciais reais.

O JAR gerado pelo Maven não contém as dependências; para este trabalho, execute pelo NetBeans.

## Funcionalidades

- Clientes, tatuadores e estilos: cadastrar, consultar, selecionar, editar e excluir.
- Tabelas não editáveis diretamente; seleção por teclado ou mouse e ordenação por coluna.
- Agendamento: cliente, tatuador, data/hora, status e zero ou vários estilos.
- Estados de agenda: Agendado, Confirmado, Concluído e Cancelado.
- Seleção múltipla de estilos com Ctrl + clique.
- Botão Atualizar cadastros na agenda para recarregar clientes, tatuadores e estilos.
- Exclusão de cliente, tatuador ou estilo vinculado é bloqueada pelas FKs, com mensagem explicativa.
- Agenda e seus estilos são gravados/excluídos em transação, com rollback em caso de erro.
- Reservas ativas do mesmo tatuador no mesmo instante são bloqueadas pelo aplicativo, com bloqueio transacional do tatuador.
- A regra de conflito vale para gravações pelo aplicativo. O SQL original não tem restrição única de horário.
- Como o banco não possui duração da sessão, não é possível detectar sobreposição entre horários diferentes.
- As operações JDBC das telas rodam em SwingWorker para não congelar a interface.
- Falhas preservam os campos digitados e não exibem mensagem de sucesso.

## Edição de telas

TelaClientes, TelaTatuadores e TelaPrincipal preservam arquivos .form para o editor visual do NetBeans.
TelaEstilosArte e TelaAgendamentos usam componentes Swing escritos em Java; edite essas telas pela aba Código.
Os menus adicionais de TelaPrincipal são ligados após initComponents(), para preservar o formulário original.
Os DAOs não exibem caixas de diálogo: propagam os erros para a interface.

## Verificação

Compilação e empacotamento Maven aprovados com o JDK incluído no NetBeans.
31 verificações automatizadas passaram: limites dos campos, e-mail, comissão, datas reais, seleção por ID, status e transações de agendamento.
As verificações de transação usam um driver JDBC simulado: conferem commit no sucesso, rollback na falha, fechamento e publicação do ID somente após commit.

Execute verificar.ps1 no PowerShell para repetir a compilação e as verificações.
Use verificar.ps1 -Banco para também consultar o MySQL real (somente leitura).
As verificações Java possuem main próprio e não são executadas automaticamente pelo Surefire.

Limite da validação realizada: a conexão real ao MySQL foi bloqueada por permissões do ambiente de execução (Permission denied: connect). Não foi possível testar o CRUD real nem conferir visualmente as telas neste ambiente. Use o diagnóstico no aplicativo e depois cadastre registros de teste no seu PC.

## Preservação do original

Os backups das versões anteriores são mantidos somente no computador de desenvolvimento, fora do versionamento.
O banco original não foi alterado por esta adaptação.

## Organização das telas no padrão Swing

A aparência original Nimbus/Swing foi restaurada: menus superiores, botões e cores padrão.
A classe OrganizacaoTelas faz somente ajustes de disposição e dimensões, sem definir tema ou cores.
Clientes e tatuadores preservam o layout GroupLayout e os arquivos .form, com tabelas que acompanham o redimensionamento.
Estilos e agendamentos possuem rótulos alinhados, espaçamento regular, botões agrupados e tabela abaixo do formulário.
As janelas internas abrem centralizadas. A janela principal mantém os menus Arquivo e Gerenciar, sem painel inicial ou barra lateral.

Verificação de apresentação: as quatro telas reais foram instanciadas em modo headless com JDBC simulado, sem dados reais. Foi conferido que as tabelas possuem área útil e os botões de texto cabem nas dimensões iniciais. Compilação e 31 verificações de regras e transações aprovadas.
Execute novamente com F6 no NetBeans para visualizar o padrão restaurado.

