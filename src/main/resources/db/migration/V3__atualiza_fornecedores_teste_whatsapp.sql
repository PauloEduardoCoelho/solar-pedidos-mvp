-- Atualização para MVP/testes reais de WhatsApp.
-- O link wa.me usa o campo whatsapp sem máscara: 55 + DDD + número.
UPDATE fornecedores
SET telefone = '(81) 99519-5163',
    whatsapp = '5581995195163',
    contato = 'Thiago';
