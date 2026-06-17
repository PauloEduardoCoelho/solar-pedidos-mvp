const state = {
  produtos: [],
  fornecedores: [],
  pedidos: [],
  lastMessage: null,
};

const $ = (selector) => document.querySelector(selector);
const itemsContainer = $('#itemsContainer');
const moneyFormatter = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

function formatCurrency(value) {
  return moneyFormatter.format(Number(value || 0));
}

function normalizeMessage(message) {
  if (!message) return 'Erro inesperado na requisição.';
  if (typeof message === 'string') return message;
  if (message.mensagem) return normalizeMessage(message.mensagem);
  if (message.message) return normalizeMessage(message.message);
  try {
    return JSON.stringify(message);
  } catch {
    return String(message);
  }
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });

  if (response.status === 204) return null;

  const contentType = response.headers.get('content-type') || '';
  const body = contentType.includes('application/json') ? await response.json() : await response.text();

  if (!response.ok) {
    throw new Error(normalizeMessage(body));
  }

  return body;
}

function showAlert(message, type = 'error') {
  const alertArea = $('#alertArea');
  alertArea.textContent = normalizeMessage(message);
  alertArea.classList.remove('hidden', 'success');

  if (type === 'success') {
    alertArea.classList.add('success');
  }
}

function hideAlert() {
  $('#alertArea').classList.add('hidden');
  $('#alertArea').textContent = '';
}

function setLoading(button, isLoading, textWhenLoading = 'Carregando...') {
  if (!button) return;

  if (isLoading) {
    button.dataset.originalText = button.textContent;
    button.textContent = textWhenLoading;
    button.disabled = true;
  } else {
    button.textContent = button.dataset.originalText || button.textContent;
    button.disabled = false;
  }
}

function getProdutoById(id) {
  return state.produtos.find((produto) => String(produto.id) === String(id));
}


function getProdutoFornecedores(produto) {
  return produto?.fornecedoresPermitidos || [];
}

function fornecedorLabel(fornecedor) {
  const extras = [];
  if (fornecedor.exclusivo) extras.push('exclusivo');
  if (fornecedor.preferencial && !fornecedor.exclusivo) extras.push('preferencial');
  return extras.length ? `${fornecedor.nome} • ${extras.join(', ')}` : fornecedor.nome;
}

function renderProdutoFornecedorOptions() {
  const container = $('#produtoFornecedores');
  const exclusivoSelect = $('#produtoFornecedorExclusivo');
  const preferencialSelect = $('#produtoFornecedorPreferencial');

  if (!container || !exclusivoSelect || !preferencialSelect) return;

  const selectedIds = getSelectedFornecedorIds();
  const currentExclusivo = exclusivoSelect.value;
  const currentPreferencial = preferencialSelect.value;

  container.innerHTML = '';
  exclusivoSelect.innerHTML = '<option value="">Nenhum fornecedor exclusivo</option>';
  preferencialSelect.innerHTML = '<option value="">Primeiro fornecedor selecionado</option>';

  if (!state.fornecedores.length) {
    container.innerHTML = '<div class="empty-selector">Nenhum fornecedor ativo cadastrado. Cadastre um fornecedor primeiro.</div>';
    updateProdutoRulesSummary();
    return;
  }

  state.fornecedores.forEach((fornecedor) => {
    const label = document.createElement('label');
    label.className = 'supplier-option';
    label.innerHTML = `
      <input type="checkbox" value="${fornecedor.id}" />
      <span>
        <strong>${fornecedor.nome}</strong>
        <small>${fornecedor.contato || 'sem contato'} • ${fornecedor.whatsapp || 'sem WhatsApp'}</small>
      </span>
    `;

    const checkbox = label.querySelector('input');
    checkbox.checked = selectedIds.includes(String(fornecedor.id));
    container.appendChild(label);

    const exclusiveOption = document.createElement('option');
    exclusiveOption.value = fornecedor.id;
    exclusiveOption.textContent = fornecedor.nome;
    exclusivoSelect.appendChild(exclusiveOption);

    const preferentialOption = document.createElement('option');
    preferentialOption.value = fornecedor.id;
    preferentialOption.textContent = fornecedor.nome;
    preferencialSelect.appendChild(preferentialOption);
  });

  exclusivoSelect.value = state.fornecedores.some((fornecedor) => String(fornecedor.id) === String(currentExclusivo)) ? currentExclusivo : '';
  preferencialSelect.value = state.fornecedores.some((fornecedor) => String(fornecedor.id) === String(currentPreferencial)) ? currentPreferencial : '';

  updateProdutoRulesSummary();
}

function getSelectedFornecedorIds() {
  const container = $('#produtoFornecedores');
  if (!container) return [];

  return [...container.querySelectorAll('input[type="checkbox"]:checked')]
    .map((input) => String(input.value));
}

function setSelectedFornecedorIds(ids = []) {
  const selectedIds = ids.map(String);
  const container = $('#produtoFornecedores');
  if (!container) return;

  container.querySelectorAll('input[type="checkbox"]').forEach((input) => {
    input.checked = selectedIds.includes(String(input.value));
  });
}

function updateProdutoRulesSummary() {
  const summary = $('#produtoRulesSummary');
  if (!summary) return;

  const exclusiveId = $('#produtoFornecedorExclusivo')?.value;
  const selectedIds = exclusiveId ? [exclusiveId] : getSelectedFornecedorIds();

  if (!selectedIds.length) {
    summary.textContent = 'Nenhum fornecedor selecionado para este produto.';
    summary.classList.add('empty');
    return;
  }

  summary.classList.remove('empty');
  const labels = selectedIds
    .map((id) => state.fornecedores.find((fornecedor) => String(fornecedor.id) === String(id)))
    .filter(Boolean)
    .map((fornecedor) => fornecedor.nome);

  const suffix = exclusiveId ? 'Regra exclusiva: ' : 'Fornecedores permitidos: ';
  summary.textContent = `${suffix}${labels.join(', ')}.`;
}

async function atualizarValidacaoFornecedorSelecionado() {
  const fornecedorSelect = $('#fornecedorSelect');
  const selectedFornecedor = fornecedorSelect.value;

  if (!selectedFornecedor) {
    hideAlert();
    return true;
  }

  const fornecedorNome = fornecedorSelect.selectedOptions[0]?.textContent || 'Fornecedor selecionado';

  for (const itemCard of document.querySelectorAll('.item-card')) {
    const produtoSelect = itemCard.querySelector('.produto-select');
    const produtoId = produtoSelect.value;

    if (!produtoId) continue;

    const fornecedores = await api(`/api/produtos/${produtoId}/fornecedores-permitidos`);
    const fornecedorAtualPermitido = fornecedores.some(
      (fornecedor) => String(fornecedor.id) === String(selectedFornecedor)
    );

    if (!fornecedorAtualPermitido) {
      const produtoNome = produtoSelect.selectedOptions[0]?.textContent || 'Produto selecionado';
      const permitidos = fornecedores.length
        ? fornecedores.map((fornecedor) => fornecedor.exclusivo ? `${fornecedor.nome} (exclusivo)` : fornecedor.nome).join(', ')
        : 'nenhum fornecedor cadastrado como permitido';

      showAlert(`Atenção: ${fornecedorNome} não pode receber o produto "${produtoNome}". Fornecedores permitidos: ${permitidos}.`);
      return false;
    }
  }

  hideAlert();
  return true;
}

function renderSelects() {
  const fornecedorSelect = $('#fornecedorSelect');
  const currentFornecedor = fornecedorSelect.value;
  fornecedorSelect.innerHTML = '<option value="">Selecione um fornecedor</option>';

  state.fornecedores.forEach((fornecedor) => {
    const option = document.createElement('option');
    option.value = fornecedor.id;
    option.textContent = `${fornecedor.nome} • ${fornecedor.contato || 'sem contato'}`;
    fornecedorSelect.appendChild(option);
  });

  fornecedorSelect.value = currentFornecedor;
  document.querySelectorAll('.produto-select').forEach((select) => fillProductOptions(select));
}

function fillProductOptions(select) {
  const currentValue = select.value;
  select.innerHTML = '<option value="">Selecione um produto</option>';

  state.produtos.forEach((produto) => {
    const option = document.createElement('option');
    option.value = produto.id;
    option.textContent = `${produto.nome} • ${produto.categoria || 'sem categoria'} • ${formatCurrency(produto.valorUnitario)}`;
    select.appendChild(option);
  });

  select.value = currentValue;
}

function addItemRow(initial = {}) {
  const itemCard = document.createElement('div');
  itemCard.className = 'item-card';
  itemCard.innerHTML = `
    <div class="item-row">
      <label class="field">
        <span>Produto</span>
        <select class="produto-select" required></select>
      </label>

      <label class="field">
        <span>Quantidade</span>
        <input class="quantidade-input" type="number" min="1" value="${initial.quantidade || 1}" required />
      </label>

      <label class="field">
        <span>Observação</span>
        <input class="observacao-input" type="text" placeholder="Ex.: entrega urgente" value="${initial.observacao || ''}" />
      </label>

      <button class="remove-button" type="button" aria-label="Remover item">×</button>
    </div>

    <div class="item-finance-row">
      <span class="unit-price">Valor unitário: -</span>
      <span class="subtotal-price">Subtotal: -</span>
    </div>

    <div class="allowed-box hidden">
      <div class="allowed-title">Fornecedores permitidos</div>
      <div class="allowed-list"></div>
    </div>
  `;

  const productSelect = itemCard.querySelector('.produto-select');
  fillProductOptions(productSelect);
  if (initial.produtoId) productSelect.value = initial.produtoId;

  productSelect.addEventListener('change', () => handleProductChange(itemCard));
  itemCard.querySelector('.quantidade-input').addEventListener('input', () => updateItemFinance(itemCard));
  itemCard.querySelector('.remove-button').addEventListener('click', () => {
    if (document.querySelectorAll('.item-card').length === 1) {
      showAlert('O pedido precisa ter pelo menos um item.');
      return;
    }
    itemCard.remove();
    atualizarValidacaoFornecedorSelecionado();
  });

  itemsContainer.appendChild(itemCard);
  updateItemFinance(itemCard);
}

function updateItemFinance(itemCard) {
  const produtoId = itemCard.querySelector('.produto-select').value;
  const quantidade = Number(itemCard.querySelector('.quantidade-input').value || 0);
  const produto = getProdutoById(produtoId);
  const unitPrice = Number(produto?.valorUnitario || 0);
  const subtotal = unitPrice * quantidade;

  itemCard.querySelector('.unit-price').textContent = produto ? `Valor unitário: ${formatCurrency(unitPrice)}` : 'Valor unitário: -';
  itemCard.querySelector('.subtotal-price').textContent = produto ? `Subtotal: ${formatCurrency(subtotal)}` : 'Subtotal: -';
}

async function handleProductChange(itemCard) {
  const produtoId = itemCard.querySelector('.produto-select').value;
  const allowedBox = itemCard.querySelector('.allowed-box');
  const allowedList = itemCard.querySelector('.allowed-list');
  allowedList.innerHTML = '';
  updateItemFinance(itemCard);

  if (!produtoId) {
    allowedBox.classList.add('hidden');
    await atualizarValidacaoFornecedorSelecionado();
    return;
  }

  try {
    const fornecedores = await api(`/api/produtos/${produtoId}/fornecedores-permitidos`);
    allowedBox.classList.remove('hidden');

    if (!fornecedores.length) {
      allowedList.innerHTML = '<span class="badge warning">Nenhum fornecedor permitido</span>';
      await atualizarValidacaoFornecedorSelecionado();
      return;
    }

    fornecedores.forEach((fornecedor) => {
      const badge = document.createElement('span');
      badge.className = 'badge';
      badge.textContent = fornecedor.exclusivo ? `${fornecedor.nome} • exclusivo` : fornecedor.nome;
      allowedList.appendChild(badge);
    });

    await atualizarValidacaoFornecedorSelecionado();
  } catch (error) {
    showAlert(error.message);
  }
}

function getPayloadFromForm() {
  const fornecedorId = Number($('#fornecedorSelect').value);
  const itens = [...document.querySelectorAll('.item-card')].map((itemCard) => ({
    produtoId: Number(itemCard.querySelector('.produto-select').value),
    quantidade: Number(itemCard.querySelector('.quantidade-input').value),
    observacao: itemCard.querySelector('.observacao-input').value.trim() || null,
  }));

  return { fornecedorId, itens };
}

function validatePayload(payload) {
  if (!payload.fornecedorId) {
    throw new Error('Selecione um fornecedor antes de gerar o pedido.');
  }

  if (!payload.itens.length) {
    throw new Error('Adicione pelo menos um item ao pedido.');
  }

  const invalidItem = payload.itens.find((item) => !item.produtoId || !item.quantidade || item.quantidade < 1);
  if (invalidItem) {
    throw new Error('Todos os itens precisam ter produto e quantidade válida.');
  }
}

async function submitPedido(event) {
  event.preventDefault();
  hideAlert();

  const submitButton = event.submitter;
  setLoading(submitButton, true, 'Gerando...');

  try {
    const payload = getPayloadFromForm();
    validatePayload(payload);

    const combinacaoValida = await atualizarValidacaoFornecedorSelecionado();
    if (!combinacaoValida) return;

    const pedido = await api('/api/pedidos', {
      method: 'POST',
      body: JSON.stringify(payload),
    });

    showAlert('Pedido gerado. Abra o WhatsApp e confirme o envio manual para entrar no histórico.', 'success');
    renderPreview(pedido);
    await loadPedidos();
  } catch (error) {
    showAlert(error.message);
  } finally {
    setLoading(submitButton, false);
  }
}

function renderPreview(pedido) {
  const message = pedido.whatsapp;
  state.lastMessage = message;

  $('#emptyPreview').classList.add('hidden');
  $('#messagePreview').classList.remove('hidden');
  $('#previewPedido').textContent = `Pedido #${pedido.pedidoId} • ${pedido.fornecedor} • Total ${formatCurrency(pedido.totalPedido)}`;
  $('#previewStatus').textContent = message.status;
  $('#previewText').value = message.mensagem;
  $('#previewLink').href = message.linkWhatsapp;
  $('#previewLink').textContent = message.linkWhatsapp;
}

async function openWhatsapp() {
  if (!state.lastMessage) return;

  try {
    const message = await api(`/api/mensagens/${state.lastMessage.id}/abrir-whatsapp`, { method: 'PATCH' });
    state.lastMessage = message;
    $('#previewStatus').textContent = message.status;
    window.open(message.linkWhatsapp, '_blank', 'noreferrer');
    await loadPedidos();
  } catch (error) {
    showAlert(error.message);
  }
}

async function confirmSent() {
  if (!state.lastMessage) return;

  try {
    const message = await api(`/api/mensagens/${state.lastMessage.id}/confirmar-envio-manual`, { method: 'PATCH' });
    state.lastMessage = message;
    $('#previewStatus').textContent = message.status;
    showAlert('Envio manual confirmado. Pedido movido para o histórico.', 'success');
    await loadPedidos();
  } catch (error) {
    showAlert(error.message);
  }
}

function renderHistory() {
  const body = $('#historyBody');
  body.innerHTML = '';

  if (!state.pedidos.length) {
    body.innerHTML = '<tr><td colspan="6" class="muted-cell">Nenhum pedido confirmado.</td></tr>';
    return;
  }

  state.pedidos.forEach((pedido) => {
    const tr = document.createElement('tr');
    const itensResumo = pedido.itens.map((item) => `${item.quantidade}x ${item.produto}<br><small>${formatCurrency(item.subtotal)}</small>`).join('<br>');
    const statusMensagem = pedido.whatsapp?.status ? ` / ${pedido.whatsapp.status}` : '';

    tr.innerHTML = `
      <td><strong>#${pedido.pedidoId}</strong></td>
      <td>${pedido.fornecedor}</td>
      <td>${itensResumo}</td>
      <td><strong>${formatCurrency(pedido.totalPedido)}</strong></td>
      <td><span class="status-pill neutral">${pedido.status}${statusMensagem}</span></td>
      <td>
        <div class="table-actions">
          <button class="small-button" type="button" data-action="view" data-id="${pedido.pedidoId}">Ver</button>
          ${pedido.whatsapp?.linkWhatsapp ? `<button class="small-button" type="button" data-action="open" data-id="${pedido.pedidoId}">WhatsApp</button>` : ''}
        </div>
      </td>
    `;

    body.appendChild(tr);
  });
}

async function handleHistoryClick(event) {
  const button = event.target.closest('button[data-action]');
  if (!button) return;

  const pedidoId = button.dataset.id;
  const action = button.dataset.action;

  try {
    const pedido = await api(`/api/pedidos/${pedidoId}`);
    renderPreview(pedido);
    document.querySelector('#pedido').scrollIntoView({ behavior: 'smooth', block: 'start' });

    if (action === 'open' && pedido.whatsapp) {
      state.lastMessage = pedido.whatsapp;
      await openWhatsapp();
    }
  } catch (error) {
    showAlert(error.message);
  }
}

function clearForm() {
  $('#fornecedorSelect').value = '';
  itemsContainer.innerHTML = '';
  addItemRow();
  hideAlert();
}

async function loadCadastros() {
  const [produtos, fornecedores] = await Promise.all([
    api('/api/produtos'),
    api('/api/fornecedores'),
  ]);

  state.produtos = produtos;
  state.fornecedores = fornecedores;

  $('#metricProdutos').textContent = produtos.length;
  $('#metricFornecedores').textContent = fornecedores.length;

  renderSelects();
  renderProdutoFornecedorOptions();
  renderProdutosTable();
  renderFornecedoresTable();
  document.querySelectorAll('.item-card').forEach(updateItemFinance);
}

async function loadPedidos() {
  const pedidos = await api('/api/pedidos');
  state.pedidos = pedidos;
  $('#metricPedidos').textContent = pedidos.length;
  renderHistory();
}

function getProdutoPayload() {
  const fornecedorExclusivoId = $('#produtoFornecedorExclusivo').value ? Number($('#produtoFornecedorExclusivo').value) : null;
  const fornecedorIds = fornecedorExclusivoId
    ? [fornecedorExclusivoId]
    : getSelectedFornecedorIds().map(Number);

  return {
    nome: $('#produtoNome').value.trim(),
    codigo: $('#produtoCodigo').value.trim(),
    categoria: $('#produtoCategoria').value.trim() || null,
    unidadeMedida: $('#produtoUnidade').value.trim() || 'un',
    valorUnitario: Number($('#produtoValor').value || 0),
    descricao: $('#produtoDescricao').value.trim() || null,
    fontePreco: $('#produtoFonte').value.trim() || null,
    fornecedorIds,
    fornecedorExclusivoId,
    fornecedorPreferencialId: fornecedorExclusivoId ? fornecedorExclusivoId : ($('#produtoFornecedorPreferencial').value ? Number($('#produtoFornecedorPreferencial').value) : null),
  };
}

function fillProdutoForm(produto) {
  $('#produtoId').value = produto.id;
  $('#produtoNome').value = produto.nome || '';
  $('#produtoCodigo').value = produto.codigo || '';
  $('#produtoCategoria').value = produto.categoria || '';
  $('#produtoUnidade').value = produto.unidadeMedida || 'un';
  $('#produtoValor').value = produto.valorUnitario || 0;
  $('#produtoDescricao').value = produto.descricao || '';
  $('#produtoFonte').value = produto.fontePreco || '';

  const regras = getProdutoFornecedores(produto);
  setSelectedFornecedorIds(regras.map((fornecedor) => fornecedor.id));

  const exclusivo = regras.find((fornecedor) => fornecedor.exclusivo);
  const preferencial = regras.find((fornecedor) => fornecedor.preferencial);
  $('#produtoFornecedorExclusivo').value = exclusivo ? exclusivo.id : '';
  $('#produtoFornecedorPreferencial').value = preferencial && !exclusivo ? preferencial.id : '';
  updateProdutoRulesSummary();
}

function clearProdutoForm() {
  $('#produtoId').value = '';
  $('#produtoForm').reset();
  $('#produtoUnidade').value = 'un';
  $('#produtoFornecedorExclusivo').value = '';
  $('#produtoFornecedorPreferencial').value = '';
  setSelectedFornecedorIds([]);
  updateProdutoRulesSummary();
}

async function saveProduto(event) {
  event.preventDefault();
  hideAlert();
  const button = event.submitter;
  setLoading(button, true, 'Salvando...');

  try {
    const id = $('#produtoId').value;
    const payload = getProdutoPayload();
    if (!payload.fornecedorIds.length) {
      throw new Error('Selecione ao menos um fornecedor que entrega este produto.');
    }
    const method = id ? 'PUT' : 'POST';
    const path = id ? `/api/produtos/${id}` : '/api/produtos';

    await api(path, { method, body: JSON.stringify(payload) });
    clearProdutoForm();
    await loadCadastros();
    showAlert('Produto salvo com sucesso.', 'success');
  } catch (error) {
    showAlert(error.message);
  } finally {
    setLoading(button, false);
  }
}

function renderProdutosTable() {
  const body = $('#produtosBody');
  body.innerHTML = '';

  if (!state.produtos.length) {
    body.innerHTML = '<tr><td colspan="4" class="muted-cell">Nenhum produto ativo.</td></tr>';
    return;
  }

  state.produtos.forEach((produto) => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>
        <strong>${produto.nome}</strong><br>
        <small>${produto.codigo} • ${produto.categoria || 'sem categoria'} • ${produto.unidadeMedida || 'un'}</small>
      </td>
      <td>${formatCurrency(produto.valorUnitario)}</td>
      <td>
        <div class="supplier-badges">
          ${renderProdutoFornecedorBadges(produto)}
        </div>
      </td>
      <td>
        <div class="table-actions">
          <button class="small-button" type="button" data-produto-action="edit" data-id="${produto.id}">Editar</button>
          <button class="small-button danger" type="button" data-produto-action="delete" data-id="${produto.id}">Excluir</button>
        </div>
      </td>
    `;
    body.appendChild(tr);
  });
}


function renderProdutoFornecedorBadges(produto) {
  const fornecedores = getProdutoFornecedores(produto);

  if (!fornecedores.length) {
    return '<span class="badge warning">sem regra</span>';
  }

  return fornecedores
    .map((fornecedor) => {
      const classe = fornecedor.exclusivo ? 'badge exclusive' : 'badge';
      return `<span class="${classe}">${fornecedorLabel(fornecedor)}</span>`;
    })
    .join('');
}

async function handleProdutoTableClick(event) {
  const button = event.target.closest('button[data-produto-action]');
  if (!button) return;

  const produto = getProdutoById(button.dataset.id);
  if (!produto) return;

  if (button.dataset.produtoAction === 'edit') {
    fillProdutoForm(produto);
    $('#produtoNome').focus();
    return;
  }

  if (!confirm(`Excluir o produto "${produto.nome}"? Ele ficará inativo para novos pedidos.`)) return;

  try {
    await api(`/api/produtos/${produto.id}`, { method: 'DELETE' });
    await loadCadastros();
    showAlert('Produto excluído/inativado com sucesso.', 'success');
  } catch (error) {
    showAlert(error.message);
  }
}

function getFornecedorPayload() {
  return {
    nome: $('#fornecedorNome').value.trim(),
    contato: $('#fornecedorContato').value.trim() || null,
    whatsapp: $('#fornecedorWhatsapp').value.trim(),
    telefone: $('#fornecedorTelefone').value.trim() || null,
    email: $('#fornecedorEmail').value.trim() || null,
    cnpj: $('#fornecedorCnpj').value.trim() || null,
  };
}

function getFornecedorById(id) {
  return state.fornecedores.find((fornecedor) => String(fornecedor.id) === String(id));
}

function fillFornecedorForm(fornecedor) {
  $('#fornecedorId').value = fornecedor.id;
  $('#fornecedorNome').value = fornecedor.nome || '';
  $('#fornecedorContato').value = fornecedor.contato || '';
  $('#fornecedorWhatsapp').value = fornecedor.whatsapp || '';
  $('#fornecedorTelefone').value = fornecedor.telefone || '';
  $('#fornecedorEmail').value = fornecedor.email || '';
  $('#fornecedorCnpj').value = fornecedor.cnpj || '';
}

function clearFornecedorForm() {
  $('#fornecedorId').value = '';
  $('#fornecedorForm').reset();
  $('#fornecedorContato').value = 'Thiago';
  $('#fornecedorWhatsapp').value = '5581995195163';
  $('#fornecedorTelefone').value = '(81) 99519-5163';
}

async function saveFornecedor(event) {
  event.preventDefault();
  hideAlert();
  const button = event.submitter;
  setLoading(button, true, 'Salvando...');

  try {
    const id = $('#fornecedorId').value;
    const payload = getFornecedorPayload();
    const method = id ? 'PUT' : 'POST';
    const path = id ? `/api/fornecedores/${id}` : '/api/fornecedores';

    await api(path, { method, body: JSON.stringify(payload) });
    clearFornecedorForm();
    await loadCadastros();
    showAlert('Fornecedor salvo com sucesso.', 'success');
  } catch (error) {
    showAlert(error.message);
  } finally {
    setLoading(button, false);
  }
}

function renderFornecedoresTable() {
  const body = $('#fornecedoresBody');
  body.innerHTML = '';

  if (!state.fornecedores.length) {
    body.innerHTML = '<tr><td colspan="3" class="muted-cell">Nenhum fornecedor ativo.</td></tr>';
    return;
  }

  state.fornecedores.forEach((fornecedor) => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>
        <strong>${fornecedor.nome}</strong><br>
        <small>${fornecedor.contato || 'sem contato'} • ${fornecedor.email || 'sem e-mail'}</small>
      </td>
      <td>${fornecedor.whatsapp}</td>
      <td>
        <div class="table-actions">
          <button class="small-button" type="button" data-fornecedor-action="edit" data-id="${fornecedor.id}">Editar</button>
          <button class="small-button danger" type="button" data-fornecedor-action="delete" data-id="${fornecedor.id}">Excluir</button>
        </div>
      </td>
    `;
    body.appendChild(tr);
  });
}

async function handleFornecedorTableClick(event) {
  const button = event.target.closest('button[data-fornecedor-action]');
  if (!button) return;

  const fornecedor = getFornecedorById(button.dataset.id);
  if (!fornecedor) return;

  if (button.dataset.fornecedorAction === 'edit') {
    fillFornecedorForm(fornecedor);
    $('#fornecedorNome').focus();
    return;
  }

  if (!confirm(`Excluir o fornecedor "${fornecedor.nome}"? Ele ficará inativo para novos pedidos.`)) return;

  try {
    await api(`/api/fornecedores/${fornecedor.id}`, { method: 'DELETE' });
    await loadCadastros();
    showAlert('Fornecedor excluído/inativado com sucesso.', 'success');
  } catch (error) {
    showAlert(error.message);
  }
}

async function boot() {
  try {
    addItemRow();
    clearFornecedorForm();
    clearProdutoForm();
    await loadCadastros();
    await loadPedidos();
  } catch (error) {
    showAlert(`Não foi possível carregar os dados iniciais: ${error.message}`);
  }
}

$('#pedidoForm').addEventListener('submit', submitPedido);
$('#addItemButton').addEventListener('click', () => addItemRow());
$('#clearFormButton').addEventListener('click', clearForm);
$('#openWhatsappButton').addEventListener('click', openWhatsapp);
$('#confirmSentButton').addEventListener('click', confirmSent);
$('#historyBody').addEventListener('click', handleHistoryClick);
$('#produtoForm').addEventListener('submit', saveProduto);
$('#produtosBody').addEventListener('click', handleProdutoTableClick);
$('#cancelProdutoEdit').addEventListener('click', clearProdutoForm);
$('#produtoFornecedores').addEventListener('change', updateProdutoRulesSummary);
$('#produtoFornecedorExclusivo').addEventListener('change', updateProdutoRulesSummary);
$('#produtoFornecedorPreferencial').addEventListener('change', updateProdutoRulesSummary);
$('#fornecedorForm').addEventListener('submit', saveFornecedor);
$('#fornecedoresBody').addEventListener('click', handleFornecedorTableClick);
$('#cancelFornecedorEdit').addEventListener('click', clearFornecedorForm);
$('#refreshButton').addEventListener('click', async (event) => {
  setLoading(event.currentTarget, true, 'Atualizando...');
  try {
    await loadCadastros();
    await loadPedidos();
    showAlert('Dados atualizados.', 'success');
  } catch (error) {
    showAlert(error.message);
  } finally {
    setLoading(event.currentTarget, false);
  }
});
$('#fornecedorSelect').addEventListener('change', async () => {
  for (const itemCard of document.querySelectorAll('.item-card')) {
    await handleProductChange(itemCard);
  }
  await atualizarValidacaoFornecedorSelecionado();
});

boot();
