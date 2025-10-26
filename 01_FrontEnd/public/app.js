// Lee API_BASE desde config.js (inyectado en runtime)
const API_BASE = (window.container.ENV && window.container.ENV.API_BASE) || 'http://localhost:9092';
const ENDPOINT = `${API_BASE}/loans`;

const form = document.getElementById('loanForm');
const formMsg = document.getElementById('formMsg');
const submitBtn = document.getElementById('submitBtn');
const resetBtn = document.getElementById('resetBtn');

const resultCard = document.getElementById('resultCard');
const statusBanner = document.getElementById('statusBanner');
const loanId = document.getElementById('loanId');
const customerId = document.getElementById('customerId');
const resAmount = document.getElementById('resAmount');
const resCurrency = document.getElementById('resCurrency');
const resTerm = document.getElementById('resTerm');
const resRate = document.getElementById('resRate');
const rateId = document.getElementById('rateId');
const resStatus = document.getElementById('resStatus');

resetBtn.addEventListener('click', () => {
  form.reset();
  formMsg.textContent = '';
  resultCard.hidden = true;
  // reset del dropdown custom
  const dd = document.querySelector('.dd[data-name="currency"]');
  if (dd) {
    dd.querySelector('input[type="hidden"]').value = 'PEN';
    dd.querySelector('.dd-label').textContent = 'PEN — Soles';
    const opts = dd.querySelectorAll('[role="option"]');
    opts.forEach(o => o.setAttribute('aria-selected', 'false'));
    if (opts[0]) opts[0].setAttribute('aria-selected', 'true');
  }
});

// === Dropdown custom minimal ===
(function initCustomDropdown(){
  const dds = document.querySelectorAll('.dd');
  dds.forEach(dd => {
    const hidden = dd.querySelector('input[type="hidden"]');
    const btn    = dd.querySelector('.dd-btn');
    const list   = dd.querySelector('.dd-list');
    const label  = dd.querySelector('.dd-label');
    const opts   = Array.from(list.querySelectorAll('[role="option"]'));

    let open = false;
    let activeIndex = -1;

    function openList() {
      dd.classList.add('open');
      btn.setAttribute('aria-expanded', 'true');
      list.focus();
      const current = hidden.value;
      activeIndex = Math.max(0, opts.findIndex(o => o.dataset.value === current));
      setActive(activeIndex);
      open = true;
    }
    function closeList() {
      dd.classList.remove('open');
      btn.setAttribute('aria-expanded', 'false');
      btn.focus();
      open = false;
    }
    function setActive(i) {
      opts.forEach(o => o.classList.remove('dd-active'));
      if (i >= 0 && i < opts.length) {
        opts[i].classList.add('dd-active');
        btn.setAttribute('aria-activedescendant', `opt-${i}`);
        opts[i].id = `opt-${i}`;
      }
    }
    function select(i) {
      if (i < 0 || i >= opts.length) return;
      const opt = opts[i];
      opts.forEach(o => o.setAttribute('aria-selected', 'false'));
      opt.setAttribute('aria-selected', 'true');
      hidden.value = opt.dataset.value;
      label.textContent = opt.textContent.trim();
      dd.classList.remove('error');
      closeList();
    }

    // Eventos mouse
    btn.addEventListener('click', () => open ? closeList() : openList());
    opts.forEach((o, i) => {
      o.addEventListener('click', () => select(i));
      o.addEventListener('mousemove', () => setActive(i));
    });

    // Teclado en botón
    btn.addEventListener('keydown', (e) => {
      if (e.key === 'ArrowDown' || e.key === 'Enter' || e.key === ' ') { e.preventDefault(); openList(); }
    });

    // Teclado en lista
    list.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') { e.preventDefault(); closeList(); return; }
      if (e.key === 'ArrowDown') { e.preventDefault(); activeIndex = Math.min(opts.length - 1, activeIndex + 1); setActive(activeIndex); return; }
      if (e.key === 'ArrowUp') { e.preventDefault(); activeIndex = Math.max(0, activeIndex - 1); setActive(activeIndex); return; }
      if (e.key === 'Enter') { e.preventDefault(); select(activeIndex); return; }
      if (/^[a-zA-Z]$/.test(e.key)) {
        const k = e.key.toLowerCase();
        const idx = opts.findIndex(o => o.textContent.trim().toLowerCase().startsWith(k));
        if (idx >= 0) { activeIndex = idx; setActive(activeIndex); }
      }
    });

    // Cerrar al hacer click fuera
    document.addEventListener('click', (e) => {
      if (!dd.contains(e.target) && open) closeList();
    });

    // Valor por defecto (precargar "PEN")
    if (!hidden.value) {
      hidden.value = 'PEN';
      label.textContent = 'PEN — Soles';
      opts.forEach(o => o.setAttribute('aria-selected', 'false'));
      if (opts[0]) opts[0].setAttribute('aria-selected', 'true');
    }
  });
})();

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  formMsg.textContent = '';
  resultCard.hidden = true;

  const currencyEl = document.getElementById('currency'); // hidden del dropdown
  if (!currencyEl.value) {
    document.querySelector('.dd[data-name="currency"]').classList.add('error');
    toast('Selecciona una moneda válida (PEN o USD).', true);
    return;
  }

  const payload = {
    firstName: document.getElementById('firstName').value.trim(),
    lastName: document.getElementById('lastName').value.trim(),
    documentNumber: document.getElementById('documentNumber').value.trim(),
    phoneNumber: document.getElementById('phoneNumber').value.trim(),
    email: document.getElementById('email').value.trim(),
    amount: Number(document.getElementById('amount').value),
    currency: currencyEl.value,
    termMonths: Number(document.getElementById('termMonths').value)
  };

  if (!payload.firstName || !payload.lastName || !payload.documentNumber || !payload.phoneNumber || !payload.email) {
    toast('Completa todos los campos obligatorios.', true);
    return;
  }
  if (!(payload.amount > 0)) {
    toast('El monto debe ser mayor a 0.', true);
    return;
  }
  if (!(payload.termMonths >= 1)) {
    toast('El plazo debe ser al menos 1 mes.', true);
    return;
  }

  setLoading(true);
try {
  const res = await fetch(ENDPOINT, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });

  if (!res.ok) {
    // Lee el cuerpo como texto si no es JSON
    const ct = res.headers.get('content-type') || '';
    let bodyText = '';
    try {
      if (ct.includes('application/json')) {
        const j = await res.json();
        bodyText = j?.message || JSON.stringify(j);
      } else {
        bodyText = (await res.text()) || '';
      }
    } catch { /* ignore */ }

    if (res.status === 400) {
      // Backend envía "No rate found" en text/plain
      const raw = (bodyText || '').trim();
      // Mensaje amigable al usuario
      const msg = (raw.toLowerCase() === 'no rate found')
        ? 'No existe una tasa disponible para las condiciones enviadas.'
        : (raw || 'Solicitud inválida.');
      toast(msg, true);
      return; // no continuar al success
    }

    if (res.status >= 500) {
      toast('Ocurrió un problema en el servidor. Vuelve a intentarlo en unos minutos.', true);
      return;
    }

    // Otros códigos: muestra algo razonable
    toast(`Error ${res.status}${bodyText ? `: ${bodyText}` : ''}`, true);
    return;
  }

  // === ÉXITO (igual que tenías) ===
  const data = await res.json();

  loanId.textContent = data.loanId || '—';
  customerId.textContent = data.customerId || '—';
  resAmount.textContent = formatMoney(data.amount);
  resCurrency.textContent = data.currency;
  resTerm.textContent = `${data.termMonths} meses`;
  resRate.textContent = (data.rate != null) ? (Number(data.rate).toFixed(2) + ' %') : '—';
  rateId.textContent = data.rateId || '—';
  resStatus.textContent = data.status || '—';

  statusBanner.className = 'ok';
  statusBanner.textContent = 'Solicitud registrada';
  resultCard.hidden = false;
  toast('Solicitud enviada con éxito.');
} catch (err) {
  console.error(err);
  toast(err.message || 'No se pudo enviar la solicitud.', true);
} finally {
  setLoading(false);
}

});

function setLoading(on) {
  submitBtn.disabled = on;
  submitBtn.textContent = on ? 'Enviando…' : 'Enviar solicitud';
}
function toast(msg, isErr = false) {
  formMsg.className = isErr ? 'error' : 'hint';
  formMsg.textContent = msg;
}
function formatMoney(v) {
  if (v == null || isNaN(v)) return '—';
  return new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN', minimumFractionDigits: 2 }).format(v);
}
async function safeJson(res) {
  try { return await res.json(); } catch { return null; }
}
