// MediCart demo: canvas captcha + lockout + OTP. The ?mode=qa hooks mirror how real products expose
// test keys (reCAPTCHA test site keys, Twilio test credentials): visible in test environments only.
(function () {
  const params = new URLSearchParams(location.search);
  const mode = params.get('mode') === 'prod' ? 'prod' : 'qa';
  const VALID_EMAIL = 'patient@medicart.test';
  const VALID_PASSWORD = 'Patient@123';
  const MAX_ATTEMPTS = 3;
  const LOCK_SECONDS = 60;
  const QA_OTP = '123456';
  const $ = (id) => document.getElementById(id);

  let captchaCode = '';
  let attemptsLeft = MAX_ATTEMPTS;
  let lockedUntil = 0;
  let otpCode = '';
  let otpAttempts = 0;
  let signedInEmail = '';

  function randomCode(len) {
    const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    let s = '';
    for (let i = 0; i < len; i++) s += alphabet[Math.floor(Math.random() * alphabet.length)];
    return s;
  }

  function drawCaptcha() {
    captchaCode = randomCode(5);
    const canvas = $('captcha-canvas');
    const ctx = canvas.getContext('2d');
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = '#fafafa';
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    for (let i = 0; i < 6; i++) {
      ctx.strokeStyle = 'hsl(' + Math.random() * 360 + ',60%,70%)';
      ctx.beginPath();
      ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height);
      ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height);
      ctx.stroke();
    }
    for (let i = 0; i < captchaCode.length; i++) {
      ctx.save();
      ctx.font = (26 + Math.random() * 8) + 'px serif';
      ctx.fillStyle = 'hsl(' + Math.random() * 360 + ',50%,35%)';
      ctx.translate(20 + i * 40, 42);
      ctx.rotate((Math.random() - 0.5) * 0.6);
      ctx.fillText(captchaCode[i], 0, 0);
      ctx.restore();
    }
    const form = $('login-form');
    if (mode === 'qa') {
      form.setAttribute('data-captcha-token', captchaCode);
    } else {
      form.removeAttribute('data-captcha-token');
    }
    $('captcha-answer').value = '';
  }

  function show(sectionId) {
    ['login-section', 'otp-section', 'dashboard-section', 'register-section'].forEach((id) => {
      $(id).classList.toggle('hidden', id !== sectionId);
    });
  }

  function setError(id, message) {
    $(id).textContent = message;
  }

  function updateAttempts() {
    $('attempts-left').textContent = attemptsLeft < MAX_ATTEMPTS && attemptsLeft > 0
      ? attemptsLeft + ' attempt' + (attemptsLeft === 1 ? '' : 's') + ' left before a 60 second lockout'
      : '';
  }

  function lockoutRemaining() {
    return Math.max(0, Math.ceil((lockedUntil - Date.now()) / 1000));
  }

  function tickLockout() {
    const remaining = lockoutRemaining();
    if (remaining > 0) {
      setError('login-error', 'Too many failed attempts. Try again in ' + remaining + ' seconds.');
      $('login-submit').disabled = true;
      $('login-form').setAttribute('data-locked', 'true');
      setTimeout(tickLockout, 1000);
    } else if ($('login-form').getAttribute('data-locked') === 'true') {
      $('login-form').removeAttribute('data-locked');
      $('login-submit').disabled = false;
      attemptsLeft = MAX_ATTEMPTS;
      setError('login-error', '');
      updateAttempts();
    }
  }

  function failLogin(message) {
    attemptsLeft -= 1;
    drawCaptcha();
    if (attemptsLeft <= 0) {
      lockedUntil = Date.now() + LOCK_SECONDS * 1000;
      tickLockout();
      return;
    }
    setError('login-error', message);
    updateAttempts();
  }

  function startOtp() {
    otpCode = mode === 'qa' ? QA_OTP : String(Math.floor(100000 + Math.random() * 900000));
    otpAttempts = 0;
    $('otp').value = '';
    setError('otp-error', '');
    // in prod mode the code is only ever "sent" to the phone: nothing on the page reveals it
    show('otp-section');
    $('otp').focus();
  }

  $('login-form').addEventListener('submit', (e) => {
    e.preventDefault();
    if (lockoutRemaining() > 0) return;
    const email = $('email').value.trim();
    const password = $('password').value;
    const answer = $('captcha-answer').value.trim().toUpperCase();
    if (!email || !password) {
      setError('login-error', 'Email and password are required.');
      return;
    }
    if (!answer) {
      setError('login-error', 'Please type the characters from the image.');
      return;
    }
    if (answer !== captchaCode) {
      failLogin('The characters did not match the image.');
      return;
    }
    if (email.toLowerCase() !== VALID_EMAIL || password !== VALID_PASSWORD) {
      failLogin('Invalid email or password.');
      return;
    }
    signedInEmail = email;
    attemptsLeft = MAX_ATTEMPTS;
    setError('login-error', '');
    updateAttempts();
    startOtp();
  });

  $('captcha-refresh').addEventListener('click', drawCaptcha);

  $('otp-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const entered = $('otp').value.trim();
    if (!/^\d{6}$/.test(entered)) {
      setError('otp-error', 'Enter the 6-digit code.');
      return;
    }
    if (entered !== otpCode) {
      otpAttempts += 1;
      if (otpAttempts >= MAX_ATTEMPTS) {
        setError('login-error', 'Too many wrong codes. Please sign in again.');
        drawCaptcha();
        show('login-section');
        return;
      }
      setError('otp-error', 'Invalid code. ' + (MAX_ATTEMPTS - otpAttempts) + ' attempts left.');
      return;
    }
    $('welcome').textContent = 'Welcome back, ' + signedInEmail;
    show('dashboard-section');
  });

  $('otp-resend').addEventListener('click', () => {
    startOtp();
    setError('otp-error', 'A new code was sent.');
  });

  $('sign-out').addEventListener('click', () => {
    signedInEmail = '';
    $('email').value = '';
    $('password').value = '';
    drawCaptcha();
    show('login-section');
  });

  // registration with a readable math captcha
  let mathAnswer = 0;
  function newMath() {
    const a = 2 + Math.floor(Math.random() * 8);
    const b = 2 + Math.floor(Math.random() * 8);
    mathAnswer = a + b;
    $('math-question').textContent = a + ' + ' + b + ' = ?';
    $('math-answer').value = '';
  }

  $('register-form').addEventListener('submit', (e) => {
    e.preventDefault();
    $('register-success').classList.add('hidden');
    const name = $('reg-name').value.trim();
    const email = $('reg-email').value.trim();
    const password = $('reg-password').value;
    if (!name || !email || !password) {
      setError('register-error', 'All fields are required.');
      return;
    }
    if (password.length < 8) {
      setError('register-error', 'Password must be at least 8 characters.');
      return;
    }
    if (parseInt($('math-answer').value, 10) !== mathAnswer) {
      setError('register-error', 'The answer to the quick check is wrong.');
      newMath();
      return;
    }
    setError('register-error', '');
    $('register-success').textContent = 'Account created for ' + email + '. You can sign in now.';
    $('register-success').classList.remove('hidden');
    $('register-form').reset();
    newMath();
  });

  $('tab-login').addEventListener('click', () => { show('login-section'); $('tab-login').classList.remove('secondary'); $('tab-register').classList.add('secondary'); });
  $('tab-register').addEventListener('click', () => { show('register-section'); $('tab-register').classList.remove('secondary'); $('tab-login').classList.add('secondary'); });

  document.body.setAttribute('data-mode', mode);
  drawCaptcha();
  newMath();
  updateAttempts();
})();
