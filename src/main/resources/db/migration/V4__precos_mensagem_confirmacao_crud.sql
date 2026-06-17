ALTER TABLE produtos
    ADD COLUMN IF NOT EXISTS valor_unitario NUMERIC(12,2),
    ADD COLUMN IF NOT EXISTS unidade_medida VARCHAR(30) NOT NULL DEFAULT 'un',
    ADD COLUMN IF NOT EXISTS fonte_preco TEXT,
    ADD COLUMN IF NOT EXISTS data_referencia_preco DATE;

ALTER TABLE itens_pedido
    ADD COLUMN IF NOT EXISTS valor_unitario_registrado NUMERIC(12,2),
    ADD COLUMN IF NOT EXISTS subtotal NUMERIC(12,2);

ALTER TABLE mensagens_pedido
    ADD COLUMN IF NOT EXISTS data_confirmacao_manual TIMESTAMP;

UPDATE produtos
SET valor_unitario = 589.00,
    unidade_medida = 'un',
    fonte_preco = 'Minha Casa Solar - Painel Solar 550W Canadian CS6W 550MS',
    data_referencia_preco = CURRENT_DATE
WHERE codigo = 'PLACA-550W';

UPDATE produtos
SET valor_unitario = 2527.82,
    unidade_medida = 'un',
    fonte_preco = 'Meu Gerador - Inversor Solar Growatt Ongrid 5kW MIN5000TL-X2',
    data_referencia_preco = CURRENT_DATE
WHERE codigo = 'INV-GROWATT-5KW';

UPDATE produtos
SET valor_unitario = 7.99,
    unidade_medida = 'metro',
    fonte_preco = 'NeoSolar - Cabo Solar Lafeber 6mm² por metro',
    data_referencia_preco = CURRENT_DATE
WHERE codigo = 'CABO-SOLAR-6MM';

UPDATE produtos
SET valor_unitario = 12.90,
    unidade_medida = 'par',
    fonte_preco = 'NeoSolar - Conector MC4 Proauto par',
    data_referencia_preco = CURRENT_DATE
WHERE codigo = 'CONECTOR-MC4';

UPDATE templates_mensagem
SET conteudo = $$Olá, {nomeContato}! Tudo bem?

Segue o pedido para confirmação.

Itens do pedido:
{itens}

Valor total registrado: {valorTotal}

O valor que temos registrado aqui é {valorTotal}. Continua o mesmo? Se sim, pode considerar o pedido confirmado.

Obrigado!$$
WHERE canal = 'WHATSAPP'
  AND ativo = TRUE;
