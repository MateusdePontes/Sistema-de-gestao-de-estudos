const $ = s => document.querySelector(s);

let auth = '';

async function api(url, corpo, metodo = corpo ? 'POST' : 'GET') {
  const headers = {};
  if (auth) headers.Authorization = auth;
  if (corpo) headers['Content-Type'] = 'application/json';
  const r = await fetch(url, { method: metodo, headers, body: corpo && JSON.stringify(corpo) });
  if (r.status === 401) throw new Error('Usuário ou senha incorretos.');
  if (r.status === 409) throw new Error('Esse usuário já existe.');
  if (!r.ok) throw new Error('Não foi possível concluir (erro ' + r.status + '). Confira os dados.');
  const texto = await r.text();
  return texto ? JSON.parse(texto) : null;
}

function criar(tag, texto) {
  const e = document.createElement(tag);
  if (texto) e.textContent = texto;
  return e;
}

async function executar(acao) {
  $('#erro').textContent = '';
  try {
    await acao();
    await carregar();
  } catch (e) {
    $('#erro').textContent = e.message;
  }
}

async function carregar() {
  const [metas, s] = await Promise.all([api('/api/metas'), api('/api/estatisticas')]);
  $('#stats').textContent = `Total: ${s.minutosTotais} min · Últimos 7 dias: ${s.minutosUltimos7Dias} min · Metas concluídas: ${s.metasConcluidas}`;

  $('#metas').replaceChildren(...metas.map(m => {
    const li = criar('li');
    const barra = criar('progress');
    barra.max = 100;
    barra.value = m.percentual;

    const form = criar('form');
    const min = criar('input');
    min.type = 'number'; min.min = 1; min.max = 1440;
    min.placeholder = 'Minutos estudados'; min.required = true;
    form.append(min, ' ', criar('button', 'Registrar'));
    form.onsubmit = ev => {
      ev.preventDefault();
      executar(() => api(`/api/metas/${m.id}/sessoes`, { minutos: Number(min.value) }));
    };

    li.append(
      criar('strong', m.materia),
      criar('div', `${m.minutosFeitos} de ${m.minutosAlvo} min (${Math.round(m.percentual)}%) · ${m.situacao.replace('_', ' ')}`),
      barra, form);

    const editar = criar('button', 'Editar');
    editar.onclick = () => li.replaceChildren(formEdicao(m));
    const excluir = criar('button', 'Excluir');
    excluir.onclick = () => {
      if (confirm(`Excluir a meta "${m.materia}" e suas sessões?`)) {
        executar(() => api(`/api/metas/${m.id}`, null, 'DELETE'));
      }
    };
    li.append(editar, ' ', excluir);
    return li;
  }));
}

$('#nova').onsubmit = ev => {
  ev.preventDefault();
  const f = ev.target;
  executar(async () => {
    await api('/api/metas', {
      materia: f.materia.value,
      minutosAlvo: f.horas.value * 60,
      prazo: f.prazo.value
    });
    f.reset();
  });
};

function formEdicao(m) {
  const form = criar('form');
  const campo = (tipo, valor) => {
    const i = criar('input');
    i.type = tipo; i.value = valor; i.required = true;
    form.append(i);
    return i;
  };
  const materia = campo('text', m.materia);
  materia.maxLength = 60;
  const minutos = campo('number', m.minutosAlvo);
  minutos.min = 1; minutos.max = 100000; minutos.title = 'Meta em minutos';
  const prazo = campo('date', m.prazo);
  const cancelar = criar('button', 'Cancelar');
  cancelar.type = 'button';
  cancelar.onclick = () => executar(async () => {});
  form.append(criar('button', 'Salvar'), cancelar);
  form.onsubmit = ev => {
    ev.preventDefault();
    executar(() => api(`/api/metas/${m.id}`,
      { materia: materia.value, minutosAlvo: Number(minutos.value), prazo: prazo.value }, 'PUT'));
  };
  return form;
}

$('#conta').onsubmit = async ev => {
  ev.preventDefault();
  const f = ev.target;
  const login = f.login.value, senha = f.senha.value;
  $('#erro').textContent = '';
  try {
    auth = '';
    if (ev.submitter?.value === 'criar') await api('/api/usuarios', { login, senha });
    auth = 'Basic ' + btoa(login + ':' + senha);
    await carregar();
    $('#login').hidden = true;
    $('#app').hidden = false;
    f.reset();
  } catch (e) {
    auth = '';
    $('#erro').textContent = e.message;
  }
};

$('#sair').onclick = () => location.reload();
