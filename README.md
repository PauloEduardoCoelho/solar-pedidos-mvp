# Solar Pedidos MVP

MVP em Java + Spring Boot + PostgreSQL para validar pedidos de materiais fotovoltaicos por fornecedor, gerar mensagem dinâmica de WhatsApp e manter histórico de pedidos confirmados.

## Requisitos

- Java 21
- Maven
- Docker Desktop
- VS Code
- Extensões recomendadas:
  - Extension Pack for Java
  - Spring Boot Extension Pack
  - Thunder Client
  - Docker
  - PostgreSQL

## Como rodar

```powershell
docker compose down -v
docker compose up -d
mvn clean spring-boot:run
```

Acesse:

```txt
http://localhost:8080/
```

## O que esta versão entrega

- Interface moderna em `src/main/resources/static`.
- Criação de pedido com validação por fornecedor permitido/exclusivo.
- Mensagem do WhatsApp sem ID no texto, sem linha de fornecedor, com saudação ao Thiago.
- Valores unitários cadastrados no banco e usados na mensagem.
- Valor total do pedido calculado automaticamente.
- Pedido só aparece no histórico após clicar em `Confirmar envio manual`.
- Correção do alerta `[object Object]`.
- CRUD completo de produtos.
- CRUD completo de fornecedores.
- Exclusão lógica: produtos/fornecedores ficam inativos para novos pedidos, preservando histórico.

## Dados de teste

Todos os fornecedores usam:

```txt
Contato: Thiago
WhatsApp: 5581995195163
Telefone: (81) 99519-5163
```

Produtos com valores iniciais:

```txt
Placa Solar 550W: R$ 589,00
Inversor Growatt 5kW: R$ 2.527,82
Cabo Solar 6mm: R$ 7,99 por metro
Conector MC4: R$ 12,90 por par
```

## Fluxo do pedido

1. Selecione um fornecedor.
2. Adicione produtos permitidos para ele.
3. Clique em `Gerar pedido e WhatsApp`.
4. Clique em `Abrir WhatsApp`.
5. Depois de enviar manualmente, clique em `Confirmar envio manual`.
6. O pedido entra no histórico.

## Testes via REST Client/Thunder Client

Existe uma coleção de exemplos em:

```txt
requests/crud-e-pedido.http
```

Ela contém exemplos de:

- listar produtos;
- criar produto;
- editar produto;
- excluir produto;
- listar fornecedores;
- criar fornecedor;
- editar fornecedor;
- excluir fornecedor;
- criar pedido válido.


## Correção aplicada nesta versão

- `GET /api/pedidos` e `GET /api/pedidos/{id}` agora rodam com `@Transactional(readOnly = true)`, evitando erro 500 ao carregar o histórico após confirmar envio manual.
- O tratamento global de exceções agora retorna a mensagem real do erro em JSON durante o desenvolvimento, em vez de apenas `Internal Server Error`.

Fluxo para testar:

1. Gere um pedido válido.
2. Clique em **Abrir WhatsApp**.
3. Clique em **Confirmar envio manual**.
4. O pedido deve aparecer imediatamente em **Pedidos recentes**.

## Regras de fornecimento no cadastro do produto

Nesta versão, a regra `produto x fornecedor` não precisa mais ser cadastrada diretamente no banco.

Ao cadastrar ou editar um produto, use os campos:

- **Fornecedores que entregam este produto**: selecione um ou mais fornecedores permitidos.
- **Fornecedor exclusivo, se houver**: quando preenchido, somente esse fornecedor poderá receber o pedido daquele produto.
- **Fornecedor preferencial, se houver**: usado para destacar a opção preferencial quando existem vários fornecedores válidos.

Para remover uma regra, edite o produto, desmarque o fornecedor na lista e salve novamente.

Essas alterações atualizam a tabela `produto_fornecedor`, que é a tabela usada pelo sistema para validar se um pedido pode ou não ser feito para determinado fornecedor.
