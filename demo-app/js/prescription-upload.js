(function () {
  const $ = (id) => document.getElementById(id);
  const MAX_BYTES = 2 * 1024 * 1024;
  const ALLOWED = ['pdf', 'jpg', 'jpeg', 'png'];
  let counter = 0;

  function extension(name) {
    const i = name.lastIndexOf('.');
    return i < 0 ? '' : name.slice(i + 1).toLowerCase();
  }

  function formatSize(bytes) {
    return bytes < 1024 * 1024 ? Math.round(bytes / 1024) + ' KB' : (bytes / (1024 * 1024)).toFixed(1) + ' MB';
  }

  $('rx-file').addEventListener('change', () => {
    const file = $('rx-file').files[0];
    $('file-info').textContent = file ? file.name + ' (' + formatSize(file.size) + ')' : '';
    $('rx-error').textContent = '';
  });

  $('rx-form').addEventListener('submit', (e) => {
    e.preventDefault();
    $('rx-success').classList.add('hidden');
    const medicine = $('medicine');
    const validUntil = $('valid-until').value;
    const file = $('rx-file').files[0];
    if (!medicine.value) return fail('Please choose a medicine.');
    if (!validUntil) return fail('Please enter the date the prescription is valid until.');
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    if (new Date(validUntil) < today) return fail('This prescription has expired.');
    if (!file) return fail('Please attach your prescription.');
    if (!ALLOWED.includes(extension(file.name))) return fail('Only PDF, JPG or PNG files are accepted.');
    if (file.size > MAX_BYTES) return fail('The file must be 2 MB or smaller.');
    if (file.size === 0) return fail('The file is empty.');
    counter += 1;
    const rx = 'RX-' + String(Date.now()).slice(-6) + '-' + counter;
    const row = document.createElement('tr');
    row.setAttribute('data-test', 'rx-row');
    row.innerHTML = '<td data-test="rx-number">' + rx + '</td><td>' + medicine.options[medicine.selectedIndex].text
      + '</td><td data-test="rx-file-name">' + file.name + '</td><td>' + validUntil + '</td><td><span class="badge" data-test="rx-status">Pending review</span></td>';
    $('rx-rows').appendChild(row);
    $('rx-table').classList.remove('hidden');
    $('rx-error').textContent = '';
    $('rx-success').textContent = 'Prescription received. Reference ' + rx + '. A pharmacist will review it before dispatch.';
    $('rx-success').classList.remove('hidden');
    $('rx-form').reset();
    $('file-info').textContent = '';
  });

  function fail(message) {
    $('rx-error').textContent = message;
    return false;
  }
})();
