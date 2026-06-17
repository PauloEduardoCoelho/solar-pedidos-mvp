INSERT INTO fornecedores (nome, cnpj, email, telefone, whatsapp, contato, ativo) VALUES
('Solar Atacado RJ', '11111111000111', 'compras@solaratacado.com.br', '(81) 99519-5163', '5581995195163', 'Thiago', TRUE),
('Tech Solar Distribuidora', '22222222000122', 'vendas@techsolar.com.br', '(81) 99519-5163', '5581995195163', 'Thiago', TRUE),
('Energia Livre Suprimentos', '33333333000133', 'contato@energialivre.com.br', '(81) 99519-5163', '5581995195163', 'Thiago', TRUE);

INSERT INTO produtos (nome, codigo, categoria, descricao, ativo) VALUES
('Placa Solar 550W', 'PLACA-550W', 'Módulo Fotovoltaico', 'Módulo fotovoltaico monocristalino 550W', TRUE),
('Inversor Growatt 5kW', 'INV-GROWATT-5KW', 'Inversor', 'Inversor on-grid Growatt 5kW', TRUE),
('Cabo Solar 6mm', 'CABO-SOLAR-6MM', 'Cabeamento', 'Cabo solar preto 6mm', TRUE),
('Conector MC4', 'CONECTOR-MC4', 'Conectores', 'Par de conector MC4', TRUE);

-- Produto 1: Placa Solar 550W pode ser pedida nos fornecedores 1 e 2.
INSERT INTO produto_fornecedor (produto_id, fornecedor_id, permitido, exclusivo, preferencial, observacao) VALUES
(1, 1, TRUE, FALSE, TRUE, 'Fornecedor preferencial para placas.'),
(1, 2, TRUE, FALSE, FALSE, 'Fornecedor alternativo para placas.'),
(1, 3, FALSE, FALSE, FALSE, 'Não comprar placa neste fornecedor.');

-- Produto 2: Inversor Growatt 5kW só pode ser pedido no fornecedor 3.
INSERT INTO produto_fornecedor (produto_id, fornecedor_id, permitido, exclusivo, preferencial, observacao) VALUES
(2, 3, TRUE, TRUE, TRUE, 'Fornecedor exclusivo para inversor Growatt.'),
(2, 1, FALSE, FALSE, FALSE, 'Fornecedor bloqueado para este inversor.'),
(2, 2, FALSE, FALSE, FALSE, 'Fornecedor bloqueado para este inversor.');

-- Produto 3: Cabo Solar 6mm pode ser pedido nos fornecedores 2 e 3.
INSERT INTO produto_fornecedor (produto_id, fornecedor_id, permitido, exclusivo, preferencial, observacao) VALUES
(3, 2, TRUE, FALSE, TRUE, 'Fornecedor preferencial para cabo.'),
(3, 3, TRUE, FALSE, FALSE, 'Fornecedor alternativo para cabo.'),
(3, 1, FALSE, FALSE, FALSE, 'Não comprar cabo neste fornecedor.');

-- Produto 4: Conector MC4 pode ser pedido nos fornecedores 1, 2 e 3.
INSERT INTO produto_fornecedor (produto_id, fornecedor_id, permitido, exclusivo, preferencial, observacao) VALUES
(4, 1, TRUE, FALSE, FALSE, NULL),
(4, 2, TRUE, FALSE, TRUE, NULL),
(4, 3, TRUE, FALSE, FALSE, NULL);

INSERT INTO templates_mensagem (nome, canal, conteudo, ativo) VALUES
('Template padrão WhatsApp', 'WHATSAPP', $$Olá, {nomeContato}! Tudo bem?

Gostaria de solicitar cotação para o pedido #{pedidoId}.

Itens solicitados:
{itens}

Fornecedor: {fornecedorNome}
Data do pedido: {dataPedido}

Aguardo retorno. Obrigado!$$, TRUE);
