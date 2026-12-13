'use strict';

const $ = id => document.getElementById(id);
let therapies = [];
let loggedIn = false;
let selectedSlot = null;
let toastTimer = null;

/* ---------- helpers ---------- */
function esc(v) {
  return String(v == null ? '' : v)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}
function money(n) { return 'Rs. ' + Number(n).toFixed(2); }
function toast(msg, isErr) {
  const t = $('toast');
  t.textContent = msg;
  t.className = 'toast' + (isErr ? ' err' : '');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.add('hidden'), 3500);
}
async function api(path, options) {
  const opts = Object.assign({ headers: { 'Content-Type': 'application/json' } }, options || {});
  const res = await fetch(path, opts);
  let data = null;
  try { data = await res.json(); } catch (e) { /* empty body */ }
  if (!res.ok) {
    const err = new Error((data && data.error) || 'Something went wrong.');
    err.status = res.status;
    throw err;
  }
  return data;
}

/* ---------- login state ---------- */
function setAuthUI(name) {
  loggedIn = !!name;
  document.querySelectorAll('.auth-only').forEach(el => el.classList.toggle('hidden', !loggedIn));
  $('btnLogin').classList.toggle('hidden', loggedIn);
  $('btnLogout').classList.toggle('hidden', !loggedIn);
  $('hello').classList.toggle('hidden', !loggedIn);
  $('hello').textContent = loggedIn ? 'Hi, ' + name : '';
  if (loggedIn) loadBookings();
}
async function checkSession() {
  try {
    const me = await api('/api/me');
    setAuthUI(me.loggedIn ? me.name : null);
  } catch (e) { setAuthUI(null); }
}

/* ---------- public data ---------- */
async function loadTherapies() {
  try {
    therapies = await api('/api/therapies');
    $('therapyGrid').innerHTML = therapies.length ? therapies.map((t, i) => `
      <article class="card therapy">
        <div class="therapy-number">0${i + 1}</div>
        <h3>${esc(t.name)}</h3>
        <p>${esc(t.description)}</p>
        <div class="meta"><span class="chip">${esc(t.duration)} minutes</span><span class="price">${money(t.price)}</span></div>
        <button class="btn btn-primary" data-book="${esc(t.therapyId)}">Book this therapy <span>→</span></button>
      </article>`).join('') : '<p class="muted">No therapies available.</p>';
    $('therapySelect').innerHTML = therapies.map(t =>
      `<option value="${esc(t.therapyId)}">${esc(t.name)} – ${esc(t.duration)} min – ${money(t.price)}</option>`).join('');
    showTherapyInfo();
  } catch (e) {
    $('therapyGrid').innerHTML = '<p class="muted">Could not load therapies. Is the server running?</p>';
  }
}
async function loadTherapists() {
  try {
    const list = await api('/api/therapists');
    $('therapistGrid').innerHTML = list.length ? list.map(t => `
      <article class="card therapist">
        <div class="avatar">${esc((t.name || '?').charAt(0).toUpperCase())}</div>
        <h3>${esc(t.name)}</h3>
        <span class="chip">${esc(t.specialization)}</span>
        <p class="therapist-note">Dedicated care, focused on your comfort.</p>
      </article>`).join('') : '<p class="muted">No therapists available.</p>';
  } catch (e) {
    $('therapistGrid').innerHTML = '<p class="muted">Could not load therapists.</p>';
  }
}
function showTherapyInfo() {
  const t = therapies.find(x => String(x.therapyId) === $('therapySelect').value);
  $('therapyInfo').textContent = t ? t.description : '';
}

/* ---------- login / register modal ---------- */
function openModal(tab) {
  $('modal').classList.remove('hidden');
  switchTab(tab || 'login');
}
function closeModal() { $('modal').classList.add('hidden'); }
function switchTab(tab) {
  const isLogin = tab === 'login';
  $('tabLogin').classList.toggle('active', isLogin);
  $('tabRegister').classList.toggle('active', !isLogin);
  $('loginForm').classList.toggle('hidden', !isLogin);
  $('registerForm').classList.toggle('hidden', isLogin);
  $('loginMsg').textContent = ''; $('registerMsg').textContent = '';
}
function setMsg(id, text, ok) {
  const el = $(id);
  el.textContent = text;
  el.className = 'form-msg ' + (ok ? 'ok' : 'err');
}
async function doLogin(ev) {
  ev.preventDefault();
  try {
    const res = await api('/api/login', { method: 'POST', body: JSON.stringify({
      email: $('loginEmail').value.trim(), password: $('loginPassword').value }) });
    $('loginForm').reset();
    closeModal();
    setAuthUI(res.name);
    toast('Welcome, ' + res.name + '!');
  } catch (e) { setMsg('loginMsg', e.message, false); }
}
async function doRegister(ev) {
  ev.preventDefault();
  try {
    const res = await api('/api/register', { method: 'POST', body: JSON.stringify({
      name: $('regName').value, phone: $('regPhone').value, email: $('regEmail').value,
      password: $('regPassword').value, gender: $('regGender').value }) });
    $('registerForm').reset();
    switchTab('login');
    setMsg('loginMsg', res.message, true);
  } catch (e) { setMsg('registerMsg', e.message, false); }
}
async function doLogout() {
  try { await api('/api/logout', { method: 'POST' }); } catch (e) { /* ignore */ }
  setAuthUI(null);
  selectedSlot = null;
  toast('Logged out successfully.');
  location.hash = '#home';
}

/* ---------- booking ---------- */
function dateLimits() {
  const now = new Date();
  const iso = d => d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  const last = new Date(now.getFullYear(), now.getMonth() + 2, 0);
  $('dateInput').min = iso(now);
  $('dateInput').max = iso(last);
}
function updateSelection() {
  const t = therapies.find(x => String(x.therapyId) === $('therapySelect').value);
  if (selectedSlot && t) {
    $('selection').textContent = t.name + ' with ' + selectedSlot.therapist + ' · ' +
      $('dateInput').value + ' · ' + selectedSlot.startTime + ' – ' + selectedSlot.endTime + ' · ' + money(t.price);
    $('btnBook').disabled = false;
  } else {
    $('selection').textContent = 'No slot selected.';
    $('btnBook').disabled = true;
  }
}
async function loadSlots() {
  selectedSlot = null; updateSelection();
  const date = $('dateInput').value;
  if (!date) { toast('Please choose a date.', true); return; }
  $('slotGrid').innerHTML = '<p class="muted">Loading slots…</p>';
  try {
    const slots = await api('/api/slots?date=' + encodeURIComponent(date));
    if (!slots.length) { $('slotGrid').innerHTML = '<p class="muted">No available slots for this date.</p>'; return; }
    $('slotGrid').innerHTML = slots.map((s, i) => `
      <button type="button" class="slot" data-i="${i}">
        <b>${esc(s.startTime)} – ${esc(s.endTime)}</b>
        <small>${esc(s.therapist)} · ${esc(s.specialization)}</small>
      </button>`).join('');
    $('slotGrid').querySelectorAll('.slot').forEach(btn => btn.addEventListener('click', () => {
      $('slotGrid').querySelectorAll('.slot').forEach(b => b.classList.remove('selected'));
      btn.classList.add('selected');
      selectedSlot = slots[Number(btn.dataset.i)];
      updateSelection();
    }));
  } catch (e) {
    $('slotGrid').innerHTML = '<p class="muted">' + esc(e.message) + '</p>';
    if (e.status === 401) setAuthUI(null);
  }
}
async function confirmBooking() {
  if (!selectedSlot) return;
  $('btnBook').disabled = true;
  try {
    const res = await api('/api/bookings', { method: 'POST', body: JSON.stringify({
      therapyId: Number($('therapySelect').value), slotId: selectedSlot.slotId }) });
    toast(res.message);
    await loadSlots();
    await loadBookings();
  } catch (e) {
    toast(e.message, true);
    await loadSlots();
  }
}

/* ---------- history ---------- */
async function loadBookings() {
  try {
    const list = await api('/api/bookings');
    $('bookingRows').innerHTML = list.length ? list.map(b => `
      <tr>
        <td>#${esc(b.bookingId)}</td><td>${esc(b.therapyName)}</td><td>${esc(b.therapistName)}</td>
        <td>${esc(b.slotDate)}</td><td>${esc(b.startTime)} – ${esc(b.endTime)}</td>
        <td>${money(b.price)}</td>
        <td><span class="badge ${esc(b.status)}">${esc(b.status)}</span></td>
        <td>${b.status === 'CONFIRMED' ? `<button class="btn btn-danger" data-cancel="${esc(b.bookingId)}">Cancel</button>` : '—'}</td>
      </tr>`).join('') : '<tr><td colspan="8" class="muted">No bookings yet.</td></tr>';
  } catch (e) { /* not logged in */ }
}
let bookingToCancel = null;
function cancelBooking(id) { bookingToCancel = id; $('cancelModal').style.display = 'flex'; }
function closeCancelModal() { $('cancelModal').style.display = 'none'; bookingToCancel = null; }
async function confirmCancelBooking() {
  if (!bookingToCancel) return;
  const id = bookingToCancel;
  closeCancelModal();
  try {
    const res = await api('/api/bookings/' + encodeURIComponent(id) + '/cancel', { method: 'POST' });
    toast(res.message);
    await loadBookings();
  } catch (e) { toast(e.message, true); }
}

/* ---------- events ---------- */
function goBook(therapyId) {
  if (!loggedIn) { openModal('login'); return; }
  if (therapyId) { $('therapySelect').value = String(therapyId); showTherapyInfo(); updateSelection(); }
  location.hash = '#book';
  $('book').scrollIntoView({ behavior: 'smooth' });
}
document.addEventListener('click', ev => {
  const bookBtn = ev.target.closest('[data-book]');
  if (bookBtn) { goBook(bookBtn.dataset.book); return; }
  const cancelBtn = ev.target.closest('[data-cancel]');
  if (cancelBtn) cancelBooking(cancelBtn.dataset.cancel);
});
$('btnLogin').addEventListener('click', () => openModal('login'));
$('btnLogout').addEventListener('click', doLogout);
$('heroBook').addEventListener('click', () => goBook());
$('modalClose').addEventListener('click', closeModal);
$('modal').addEventListener('click', ev => { if (ev.target === $('modal')) closeModal(); });
$('tabLogin').addEventListener('click', () => switchTab('login'));
$('tabRegister').addEventListener('click', () => switchTab('register'));
$('loginForm').addEventListener('submit', doLogin);
$('registerForm').addEventListener('submit', doRegister);
$('therapySelect').addEventListener('change', () => { showTherapyInfo(); updateSelection(); });
$('btnSlots').addEventListener('click', loadSlots);
$('btnBook').addEventListener('click', confirmBooking);
$('dateInput').addEventListener('change', () => { selectedSlot = null; updateSelection(); });
$('keepBooking').addEventListener('click', closeCancelModal);
$('confirmCancel').addEventListener('click', confirmCancelBooking);
$('cancelModal').addEventListener('click', ev => { if (ev.target === $('cancelModal')) closeCancelModal(); });
dateLimits();
loadTherapies();
loadTherapists();
checkSession();
