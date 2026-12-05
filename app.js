// ==========================================
// Red'sGCR Mobile Web App Engine
// ==========================================

const INITIAL_ACCOUNTS = [
  {"player_id":"114043715","kid":"713"},{"player_id":"111616741","kid":"713"},{"player_id":"105318139","kid":"713"},{"player_id":"341739225","kid":"713"},
  {"player_id":"152147729","kid":"713"},{"player_id":"267650381","kid":"713"},{"player_id":"105429746","kid":"727"},{"player_id":"491081630","kid":"727"},
  {"player_id":"491917100","kid":"727"},{"player_id":"592811488","kid":"746"},{"player_id":"468250321","kid":"713"},{"player_id":"470749366","kid":"713"},
  {"player_id":"622883150","kid":"713"},{"player_id":"244906201","kid":"727"},{"player_id":"492163905","kid":"713"},{"player_id":"621080677","kid":"713"},
  {"player_id":"566491458","kid":"727"},{"player_id":"720206780","kid":"713"},{"player_id":"717585318","kid":"713"},{"player_id":"466821870","kid":"1824"},
  {"player_id":"565361027","kid":"745"},{"player_id":"365023269","kid":"727"},{"player_id":"718338876","kid":"713"},{"player_id":"721764738","kid":"713"},
  {"player_id":"722927761","kid":"713"},{"player_id":"720501613","kid":"713"},{"player_id":"721977725","kid":"713"},{"player_id":"721649933","kid":"713"},
  {"player_id":"725123138","kid":"713"},{"player_id":"720257005","kid":"713"},{"player_id":"757805703","kid":"713"},{"player_id":"755872439","kid":"713"},
  {"player_id":"756904708","kid":"713"},{"player_id":"759018097","kid":"713"},{"player_id":"758788939","kid":"713"},{"player_id":"757772973","kid":"713"},
  {"player_id":"757330695","kid":"713"},{"player_id":"755332098","kid":"713"},{"player_id":"793981278","kid":"713"},{"player_id":"101528106","kid":"713"},
  {"player_id":"102808912","kid":"713"},{"player_id":"106104219","kid":"713"},{"player_id":"135156491","kid":"713"},{"player_id":"772433652","kid":"713"},
  {"player_id":"486825140","kid":"713"},{"player_id":"108037800","kid":"713"},{"player_id":"441463591","kid":"713"},{"player_id":"105088427","kid":"713"},
  {"player_id":"108593680","kid":"713"},{"player_id":"164308468","kid":"713"},{"player_id":"107267423","kid":"713"},{"player_id":"103035662","kid":"713"},
  {"player_id":"136840825","kid":"713"},{"player_id":"93259888","kid":"713"},{"player_id":"104575871","kid":"713"},{"player_id":"125135072","kid":"713"},
  {"player_id":"111287302","kid":"713"},{"player_id":"104100633","kid":"713"},{"player_id":"105940534","kid":"713"},{"player_id":"440942158","kid":"713"},
  {"player_id":"105637235","kid":"713"},{"player_id":"653173534","kid":"713"},{"player_id":"290632244","kid":"713"},{"player_id":"441294848","kid":"713"},
  {"player_id":"93348622","kid":"713"},{"player_id":"108856694","kid":"713"},{"player_id":"134176434","kid":"713"},{"player_id":"186730193","kid":"713"},
  {"player_id":"778102016","kid":"713"},{"player_id":"586846862","kid":"713"},{"player_id":"140923008","kid":"713"},{"player_id":"93347967","kid":"713"},
  {"player_id":"59315209","kid":"713"},{"player_id":"806014350","kid":"713"},{"player_id":"622984888","kid":"713"},{"player_id":"234270823","kid":"746"},
  {"player_id":"364873758","kid":"749"},{"player_id":"290181588","kid":"1824"},{"player_id":"112073389","kid":"713"},{"player_id":"736717631","kid":"4219"},
  {"player_id":"486209470","kid":"2944"},{"player_id":"106891152","kid":"713"},{"player_id":"153094993","kid":"713"},{"player_id":"118345634","kid":"713"},
  {"player_id":"261494832","kid":"713"},{"player_id":"108872976","kid":"713"},{"player_id":"107857151","kid":"713"},{"player_id":"108954164","kid":"713"},
  {"player_id":"101577588","kid":"713"},{"player_id":"106866065","kid":"713"},{"player_id":"750439698","kid":"713"},{"player_id":"734163999","kid":"713"},
  {"player_id":"770582383","kid":"713"},{"player_id":"770352800","kid":"713"},{"player_id":"460514780","kid":"713"},{"player_id":"239730170","kid":"713"},
  {"player_id":"330952298","kid":"713"},{"player_id":"691525775","kid":"713"},{"player_id":"494605069","kid":"713"},{"player_id":"132844678","kid":"713"},
  {"player_id":"135500550","kid":"713"},{"player_id":"538805660","kid":"713"},{"player_id":"101872168","kid":"713"},{"player_id":"444661355","kid":"713"},
  {"player_id":"92553562","kid":"713"},{"player_id":"122102957","kid":"713"},{"player_id":"102593292","kid":"713"},{"player_id":"104679014","kid":"713"},
  {"player_id":"254759729","kid":"713"},{"player_id":"601478038","kid":"713"},{"player_id":"136842296","kid":"713"},{"player_id":"105287061","kid":"713"},
  {"player_id":"107530070","kid":"713"},{"player_id":"104096320","kid":"713"},{"player_id":"108127444","kid":"713"},{"player_id":"100975297","kid":"713"},
  {"player_id":"108979662","kid":"713"},{"player_id":"103999665","kid":"713"},{"player_id":"105710045","kid":"713"},{"player_id":"104149794","kid":"713"},
  {"player_id":"817417171","kid":"2943"},{"player_id":"718568192","kid":"713"},{"player_id":"632932134","kid":"713"},{"player_id":"67806106","kid":"713"},
  {"player_id":"101003905","kid":"713"},{"player_id":"99694705","kid":"713"},{"player_id":"141606878","kid":"713"},{"player_id":"164707836","kid":"713"},
  {"player_id":"309557865","kid":"713"},{"player_id":"296022164","kid":"713"},{"player_id":"98066102","kid":"713"},{"player_id":"893028164","kid":"713"}
];

// Simple MD5 Implementation for browser API signing
function md5(string) {
  function rotateLeft(lValue, iShiftBits) {
    return (lValue << iShiftBits) | (lValue >>> (32 - iShiftBits));
  }
  function addUnsigned(lX, lY) {
    var lX4, lY4, lX8, lY8, lResult;
    lX8 = (lX & 0x80000000);
    lY8 = (lY & 0x80000000);
    lX4 = (lX & 0x40000000);
    lY4 = (lY & 0x40000000);
    lResult = (lX & 0x3FFFFFFF) + (lY & 0x3FFFFFFF);
    if (lX4 & lY4) return (lResult ^ 0x80000000 ^ lX8 ^ lY8);
    if (lX4 | lY4) {
      if (lResult & 0x40000000) return (lResult ^ 0xC0000000 ^ lX8 ^ lY8);
      else return (lResult ^ 0x40000000 ^ lX8 ^ lY8);
    } else return (lResult ^ lX8 ^ lY8);
  }
  function F(x, y, z) { return (x & y) | ((~x) & z); }
  function G(x, y, z) { return (x & z) | (y & (~z)); }
  function H(x, y, z) { return (x ^ y ^ z); }
  function I(x, y, z) { return (y ^ (x | (~z))); }

  function FF(a, b, c, d, x, s, ac) {
    a = addUnsigned(a, addUnsigned(addUnsigned(F(b, c, d), x), ac));
    return addUnsigned(rotateLeft(a, s), b);
  }
  function GG(a, b, c, d, x, s, ac) {
    a = addUnsigned(a, addUnsigned(addUnsigned(G(b, c, d), x), ac));
    return addUnsigned(rotateLeft(a, s), b);
  }
  function HH(a, b, c, d, x, s, ac) {
    a = addUnsigned(a, addUnsigned(addUnsigned(H(b, c, d), x), ac));
    return addUnsigned(rotateLeft(a, s), b);
  }
  function II(a, b, c, d, x, s, ac) {
    a = addUnsigned(a, addUnsigned(addUnsigned(I(b, c, d), x), ac));
    return addUnsigned(rotateLeft(a, s), b);
  }

  function convertToWordArray(string) {
    var lWordCount;
    var lMessageLength = string.length;
    var lNumberOfWords_temp1 = lMessageLength + 8;
    var lNumberOfWords_temp2 = (lNumberOfWords_temp1 - (lNumberOfWords_temp1 % 64)) / 64;
    var lNumberOfWords = (lNumberOfWords_temp2 + 1) * 16;
    var lWordArray = Array(lNumberOfWords - 1);
    var lBytePosition = 0;
    var lByteCount = 0;
    while (lByteCount < lMessageLength) {
      lWordCount = (lByteCount - (lByteCount % 4)) / 4;
      lBytePosition = (lByteCount % 4) * 8;
      lWordArray[lWordCount] = (lWordArray[lWordCount] | (string.charCodeAt(lByteCount) << lBytePosition));
      lByteCount++;
    }
    lWordCount = (lByteCount - (lByteCount % 4)) / 4;
    lBytePosition = (lByteCount % 4) * 8;
    lWordArray[lWordCount] = lWordArray[lWordCount] | (0x80 << lBytePosition);
    lWordArray[lNumberOfWords - 2] = lMessageLength << 3;
    lWordArray[lNumberOfWords - 1] = lMessageLength >>> 29;
    return lWordArray;
  }

  function wordToHex(lValue) {
    var WordToHexValue = "", WordToHexValue_temp = "", lByte, lCount;
    for (lCount = 0; lCount <= 3; lCount++) {
      lByte = (lValue >>> (lCount * 8)) & 255;
      WordToHexValue_temp = "0" + lByte.toString(16);
      WordToHexValue = WordToHexValue + WordToHexValue_temp.substr(WordToHexValue_temp.length - 2, 2);
    }
    return WordToHexValue;
  }

  var x = Array();
  var k, AA, BB, CC, DD, a, b, c, d;
  var S11 = 7, S12 = 12, S13 = 17, S14 = 22;
  var S21 = 5, S22 = 9, S23 = 14, S24 = 20;
  var S31 = 4, S32 = 11, S33 = 16, S34 = 23;
  var S41 = 6, S42 = 10, S43 = 15, S44 = 21;

  x = convertToWordArray(string);
  a = 0x67452301; b = 0xEFCDAB89; c = 0x98BADCFE; d = 0x10325476;

  for (k = 0; k < x.length; k += 16) {
    AA = a; BB = b; CC = c; DD = d;
    a = FF(a, b, c, d, x[k + 0], S11, 0xD76AA478); d = FF(d, a, b, c, x[k + 1], S12, 0xE8C7B756); c = FF(c, d, a, b, x[k + 2], S13, 0x242070DB); b = FF(b, c, d, a, x[k + 3], S14, 0xC1BDCEEE);
    a = FF(a, b, c, d, x[k + 4], S11, 0xF57C0FAF); d = FF(d, a, b, c, x[k + 5], S12, 0x4787C62A); c = FF(c, d, a, b, x[k + 6], S13, 0xA8304613); b = FF(b, c, d, a, x[k + 7], S14, 0xFD469501);
    a = FF(a, b, c, d, x[k + 8], S11, 0x698098D8); d = FF(d, a, b, c, x[k + 9], S12, 0x8B44F7AF); c = FF(c, d, a, b, x[k + 10], S13, 0xFFFF5BB1); b = FF(b, c, d, a, x[k + 11], S14, 0x895CD7BE);
    a = FF(a, b, c, d, x[k + 12], S11, 0x6B901122); d = FF(d, a, b, c, x[k + 13], S12, 0xFD987193); c = FF(c, d, a, b, x[k + 14], S13, 0xA679438E); b = FF(b, c, d, a, x[k + 15], S14, 0x49B40821);
    a = GG(a, b, c, d, x[k + 1], S21, 0xF61E2562); d = GG(d, a, b, c, x[k + 6], S22, 0xC040B340); c = GG(c, d, a, b, x[k + 11], S23, 0x265E5A51); b = GG(b, c, d, a, x[k + 0], S24, 0xE9B6C7AA);
    a = GG(a, b, c, d, x[k + 5], S21, 0xD62D1056); d = GG(d, a, b, c, x[k + 10], S22, 0x2441453); c = GG(c, d, a, b, x[k + 15], S23, 0xD8A1E681); b = GG(b, c, d, a, x[k + 4], S24, 0xE7D3FBC8);
    a = GG(a, b, c, d, x[k + 9], S21, 0x21E1CDE6); d = GG(d, a, b, c, x[k + 14], S22, 0xC33707D6); c = GG(c, d, a, b, x[k + 3], S23, 0xF4D50D87); b = GG(b, c, d, a, x[k + 8], S24, 0x455A14ED);
    a = GG(a, b, c, d, x[k + 13], S21, 0xA9E3E905); d = GG(d, a, b, c, x[k + 2], S22, 0xFCEFA3F8); c = GG(c, d, a, b, x[k + 7], S23, 0x676F02D9); b = GG(b, c, d, a, x[k + 12], S24, 0x8D2A4C8A);
    a = HH(a, b, c, d, x[k + 5], S31, 0xFFFA3942); d = HH(d, a, b, c, x[k + 8], S32, 0x8771F681); c = HH(c, d, a, b, x[k + 11], S33, 0x6D9D6122); b = HH(b, c, d, a, x[k + 14], S34, 0xFDE5380C);
    a = HH(a, b, c, d, x[k + 1], S31, 0xA4BEEA44); d = HH(d, a, b, c, x[k + 4], S32, 0x4BDECFA9); c = HH(c, d, a, b, x[k + 7], S33, 0xF6BB4B60); b = HH(b, c, d, a, x[k + 10], S34, 0xBEBFBC70);
    a = HH(a, b, c, d, x[k + 13], S31, 0x289B7EC6); d = HH(d, a, b, c, x[k + 0], S32, 0xEAA127FA); c = HH(c, d, a, b, x[k + 3], S33, 0xD4EF3085); b = HH(b, c, d, a, x[k + 6], S34, 0x4881D05);
    a = HH(a, b, c, d, x[k + 9], S31, 0xD9D4D039); d = HH(d, a, b, c, x[k + 12], S32, 0xE6DB99E5); c = HH(c, d, a, b, x[k + 15], S33, 0x1FA27CF8); b = HH(b, c, d, a, x[k + 2], S34, 0xC4AC5665);
    a = II(a, b, c, d, x[k + 0], S41, 0xF4292244); d = II(d, a, b, c, x[k + 7], S42, 0x432AFF97); c = II(c, d, a, b, x[k + 14], S43, 0xAB9423A7); b = II(b, c, d, a, x[k + 5], S44, 0xFC93A039);
    a = II(a, b, c, d, x[k + 12], S41, 0x655B59C3); d = II(d, a, b, c, x[k + 3], S42, 0x8F0CCC92); c = II(c, d, a, b, x[k + 10], S43, 0xFFEFF47D); b = II(b, c, d, a, x[k + 1], S44, 0x85845DD1);
    a = II(a, b, c, d, x[k + 8], S41, 0x6FA87E4F); d = II(d, a, b, c, x[k + 15], S42, 0xFE2CE6E0); c = II(c, d, a, b, x[k + 6], S43, 0xA3014314); b = II(b, c, d, a, x[k + 4], S41, 0xF7537E82); d = II(d, a, b, c, x[k + 11], S42, 0xBD3AF235); c = II(c, d, a, b, x[k + 2], S43, 0x2AD7D2BB); b = II(b, c, d, a, x[k + 9], S44, 0xEB86D391);
    a = addUnsigned(a, AA); b = addUnsigned(b, BB); c = addUnsigned(c, CC); d = addUnsigned(d, DD);
  }
  return (wordToHex(a) + wordToHex(b) + wordToHex(c) + wordToHex(d)).toLowerCase();
}

// Storage Helpers
const STORE_PLAYERS = 'redsgcr_players';
const STORE_REDEEMED = 'redsgcr_redeemed';
const STORE_EXPIRED = 'redsgcr_expired';
const STORE_ERRORS = 'redsgcr_errors_';
const STORE_LATEST_CODE = 'redsgcr_latest_code';

function getAccounts() {
  const data = localStorage.getItem(STORE_PLAYERS);
  if (!data) {
    localStorage.setItem(STORE_PLAYERS, JSON.stringify(INITIAL_ACCOUNTS));
    return INITIAL_ACCOUNTS;
  }
  return JSON.parse(data);
}

function saveAccounts(accounts) {
  localStorage.setItem(STORE_PLAYERS, JSON.stringify(accounts));
}

function getRedeemed(code) {
  const data = JSON.parse(localStorage.getItem(STORE_REDEEMED) || '{}');
  return new Set(data[code.trim()] || []);
}

function markRedeemed(code, playerId) {
  const data = JSON.parse(localStorage.getItem(STORE_REDEEMED) || '{}');
  const c = code.trim();
  const list = new Set(data[c] || []);
  list.add(playerId);
  data[c] = Array.from(list);
  localStorage.setItem(STORE_REDEEMED, JSON.stringify(data));
}

function markError(code, playerId) {
  const key = STORE_ERRORS + code.trim();
  const list = new Set(JSON.parse(localStorage.getItem(key) || '[]'));
  list.add(playerId);
  localStorage.setItem(key, JSON.stringify(Array.from(list)));
}

function getErrorCount(code) {
  const key = STORE_ERRORS + code.trim();
  const list = JSON.parse(localStorage.getItem(key) || '[]');
  return list.length;
}

function isExpired(code) {
  const set = new Set(JSON.parse(localStorage.getItem(STORE_EXPIRED) || '[]'));
  return set.has(code.trim());
}

function markExpired(code) {
  const set = new Set(JSON.parse(localStorage.getItem(STORE_EXPIRED) || '[]'));
  set.add(code.trim());
  localStorage.setItem(STORE_EXPIRED, JSON.stringify(Array.from(set)));
}

// Global App State
let running = false;
let stopRequested = false;

// UI View Binding & Listeners
document.addEventListener('DOMContentLoaded', () => {
  renderAccounts();
  renderStatus();

  // Tab Switching
  document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', () => {
      document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
      document.querySelectorAll('.tab-panel').forEach(p => p.classList.remove('active'));
      item.classList.add('active');
      document.getElementById(item.dataset.tab).classList.add('active');
      if (item.dataset.tab === 'tab-ids') renderAccounts();
      if (item.dataset.tab === 'tab-status') renderStatus();
    });
  });

  // Extract Codes
  document.getElementById('btnExtract').addEventListener('click', () => {
    const text = document.getElementById('etCodes').value;
    const labelled = /(?:code|cdk)[\s:]*([a-zA-Z0-9_-]{4,25})/gi;
    let found = [];
    let match;
    while ((match = labelled.exec(text)) !== null) {
      if (/\d/.test(match[1])) found.push(match[1]);
    }
    if (found.length === 0) {
      const candidates = text.split('\n').map(l => l.trim().replace(/[`*_~]/g, ''));
      found = candidates.filter(c => /^[a-zA-Z0-9_-]{4,25}$/.test(c) && /\d/.test(c) && c.length >= 6);
    }
    const unique = Array.from(new Set(found.map(c => c.trim())));
    if (unique.length > 0) {
      document.getElementById('etCodes').value = unique.join(' ');
      alert(`Found ${unique.length} code(s)!`);
    } else {
      alert('No codes detected in that text.');
    }
  });

  // Redeem Action
  document.getElementById('btnRedeem').addEventListener('click', startRedeem);
  document.getElementById('btnStop').addEventListener('click', () => {
    stopRequested = true;
    log('Stopping requested...');
  });

  // Clear Log
  document.getElementById('btnClearLog').addEventListener('click', () => {
    document.getElementById('tvLog').textContent = '';
    document.getElementById('tvProgress').textContent = '';
    document.getElementById('progressBarFill').style.width = '0%';
  });

  document.getElementById('btnDismissFailed').addEventListener('click', () => {
    document.getElementById('cardFailedAccounts').style.display = 'none';
  });

  // Add Account Action
  document.getElementById('btnAddId').addEventListener('click', () => {
    const pid = document.getElementById('etPid').value.trim();
    const kid = document.getElementById('etKid').value.trim();
    if (!pid || !/^\d+$/.test(pid)) return alert('Enter a valid numerical Governor ID.');
    if (!kid || !/^\d+$/.test(kid)) return alert('Enter a valid numerical State #.');

    const accounts = getAccounts();
    const idx = accounts.findIndex(a => a.player_id === pid);
    if (idx >= 0) accounts[idx].kid = kid;
    else accounts.push({ player_id: pid, kid: kid });

    saveAccounts(accounts);
    document.getElementById('etPid').value = '';
    document.getElementById('etKid').value = '';
    renderAccounts();
    alert(`Registered Governor ID ${pid} (State #${kid})!`);
  });

  // File Import / Export
  document.getElementById('btnImport').addEventListener('click', () => {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'application/json,text/plain';
    input.onchange = (e) => {
      const file = e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = (evt) => {
        try {
          const json = JSON.parse(evt.target.result);
          const current = getAccounts();
          const seen = new Set(current.map(a => a.player_id));
          let added = 0;
          for (const k in json) {
            const arr = Array.isArray(json[k]) ? json[k] : [];
            for (const item of arr) {
              if (item && item.player_id && item.kid && !seen.has(item.player_id)) {
                current.push({ player_id: item.player_id, kid: item.kid });
                seen.add(item.player_id);
                added++;
              }
            }
          }
          saveAccounts(current);
          renderAccounts();
          alert(`Successfully imported ${added} new Governor ID(s)!`);
        } catch (err) {
          alert('Could not parse JSON file: ' + err.message);
        }
      };
      reader.readAsText(file);
    };
    input.click();
  });

  document.getElementById('btnExport').addEventListener('click', () => {
    const accounts = getAccounts();
    const dataStr = "data:text/json;charset=utf-8," + encodeURIComponent(JSON.stringify({ app: accounts }, null, 2));
    const a = document.createElement('a');
    a.href = dataStr;
    a.download = 'registered_players.json';
    a.click();
  });
});

// Render Governors List
function renderAccounts() {
  const accounts = getAccounts();
  const latestCode = localStorage.getItem(STORE_LATEST_CODE) || '';
  const erroredSet = latestCode ? new Set(JSON.parse(localStorage.getItem(STORE_ERRORS + latestCode) || '[]')) : new Set();

  const container = document.getElementById('accountList');
  const header = document.getElementById('tvIdsHeader');
  header.textContent = latestCode
    ? `Registered Governor IDs (${accounts.length}) — Last Code Run: ${latestCode}`
    : `Registered Governor IDs (${accounts.length})`;

  container.innerHTML = '';

  accounts.forEach(acc => {
    const hasError = erroredSet.has(acc.player_id);
    const item = document.createElement('div');
    item.className = 'account-item';
    item.style.borderColor = hasError ? 'var(--status-error)' : 'var(--border-color)';

    item.innerHTML = `
      <div class="account-info">
        <div class="account-id" style="color: ${hasError ? 'var(--status-error)' : 'var(--text-primary)'};">
          Governor ID: ${acc.player_id}
          ${hasError ? `<span style="font-size:10px; background:rgba(255,82,82,0.15); border:1px solid var(--status-error); color:var(--status-error); padding:2px 6px; border-radius:10px; margin-left:6px;">✖ FAILED (${latestCode})</span>` : ''}
        </div>
        <div class="account-state">State: #${acc.kid}</div>
      </div>
      <div>
        <button class="btn-icon btn-edit" title="Edit ID" style="color:var(--status-claimed); margin-right:4px;">✏️</button>
        <button class="btn-icon btn-delete" title="Remove ID">&times;</button>
      </div>
    `;

    item.querySelector('.btn-edit').addEventListener('click', () => {
      const newPid = prompt("Edit Governor ID:", acc.player_id);
      if (!newPid) return;
      const newKid = prompt("Edit State #:", acc.kid);
      if (!newKid) return;

      const current = getAccounts().filter(a => a.player_id !== acc.player_id);
      current.push({ player_id: newPid.trim(), kid: newKid.trim() });
      saveAccounts(current);
      renderAccounts();
    });

    item.querySelector('.btn-delete').addEventListener('click', () => {
      if (confirm(`Remove Governor ID ${acc.player_id}?`)) {
        const updated = getAccounts().filter(a => a.player_id !== acc.player_id);
        saveAccounts(updated);
        renderAccounts();
      }
    });

    container.appendChild(item);
  });
}

// Render Status Panel
function renderStatus() {
  const accounts = getAccounts();
  const statusEl = document.getElementById('tvStatus');
  statusEl.textContent = `Registered Governor Accounts: ${accounts.length}\nSystem Status: Online & Operational`;
}

// Logger helper
function log(msg) {
  const el = document.getElementById('tvLog');
  el.textContent += msg + '\n';
  const scroll = document.getElementById('scrollLog');
  scroll.scrollTop = scroll.scrollHeight;
}

// Redeem Controller
async function startRedeem() {
  if (running) return;
  const text = document.getElementById('etCodes').value;
  const codes = Array.from(new Set(text.split(/[\s,]+/).map(c => c.trim()).filter(c => c.length > 0)));

  if (codes.length === 0) return alert('Enter at least one gift code.');
  const accounts = getAccounts();
  if (accounts.length === 0) return alert('Add at least one Governor ID first.');

  running = true;
  stopRequested = false;
  document.getElementById('btnRedeem').disabled = true;
  document.getElementById('btnStop').disabled = false;
  document.getElementById('tvLog').textContent = '';
  document.getElementById('cardFailedAccounts').style.display = 'none';

  const erroredMap = new Map();

  try {
    for (const code of codes) {
      if (stopRequested) break;
      await processCode(code, accounts, erroredMap);
    }
  } catch (err) {
    log('Error: ' + err.message);
  } finally {
    if (erroredMap.size > 0) {
      log('\n=========================================');
      log('   FAILED / USER INFO ERROR ACCOUNTS');
      log('=========================================');
      erroredMap.forEach((errMsg, accStr) => {
        log(`  ✖ ID: ${accStr} -> ${errMsg}`);
      });
      log(`Total Failed: ${erroredMap.size} account(s)`);
      log('=========================================\n');
      showInteractiveFailedAccounts(erroredMap);
    } else {
      log('\nAll accounts processed successfully with zero errors!\n');
    }
    log(stopRequested ? '--- Stopped ---' : '--- Finished ---');
    running = false;
    document.getElementById('btnRedeem').disabled = false;
    document.getElementById('btnStop').disabled = true;
  }
}

function showInteractiveFailedAccounts(erroredMap) {
  const card = document.getElementById('cardFailedAccounts');
  const header = document.getElementById('tvFailedHeader');
  const container = document.getElementById('containerFailedList');

  card.style.display = 'flex';
  header.textContent = `Failed / Errored Accounts (${erroredMap.size})`;
  container.innerHTML = '';

  erroredMap.forEach((errMsg, accStr) => {
    const match = accStr.match(/(\d+)\s*\(State\s*#(\d+)\)/);
    const pid = match ? match[1] : accStr;
    const kid = match ? match[2] : '';

    const row = document.createElement('div');
    row.className = 'account-item';
    row.style.padding = '8px 12px';
    row.style.borderColor = 'var(--status-error)';

    row.innerHTML = `
      <div class="account-info">
        <div class="account-id" style="color:var(--status-error); font-size:13px;">ID: ${pid} (State #${kid})</div>
        <div class="account-state" style="font-size:11px;">${errMsg}</div>
      </div>
      <div>
        <button class="btn-icon btn-failed-edit" title="Edit ID" style="color:var(--status-claimed); margin-right:4px;">✏️</button>
        <button class="btn-icon btn-failed-delete" title="Remove ID">&times;</button>
      </div>
    `;

    row.querySelector('.btn-failed-edit').addEventListener('click', () => {
      const newPid = prompt("Edit Governor ID:", pid);
      if (!newPid) return;
      const newKid = prompt("Edit State #:", kid);
      if (!newKid) return;

      const current = getAccounts().filter(a => a.player_id !== pid);
      current.push({ player_id: newPid.trim(), kid: newKid.trim() });
      saveAccounts(current);
      renderAccounts();
      row.querySelector('.account-id').textContent = `ID: ${newPid} (State #${newKid})`;
    });

    row.querySelector('.btn-failed-delete').addEventListener('click', () => {
      if (confirm(`Delete Governor ID ${pid} permanently?`)) {
        const updated = getAccounts().filter(a => a.player_id !== pid);
        saveAccounts(updated);
        renderAccounts();
        row.remove();
        if (container.children.length === 0) {
          card.style.display = 'none';
        }
      }
    });

    container.appendChild(row);
  });
}

// API Call Execution
async function processCode(code, accounts, erroredMap) {
  localStorage.setItem(STORE_LATEST_CODE, code);
  if (isExpired(code)) {
    return log(`Code ${code} is already known to be expired. Skipping.`);
  }

  const redeemed = getRedeemed(code);
  const todo = accounts.filter(a => !redeemed.has(a.player_id));

  if (todo.length === 0) {
    return log(`Code ${code}: All ${accounts.length} ID(s) already redeemed.`);
  }

  log(`\nCode ${code} -> ${todo.length} ID(s)`);
  let success = 0, claimed = 0, other = 0;

  for (let i = 0; i < todo.length; i++) {
    if (stopRequested) break;
    const acc = todo[i];

    const res = await redeemApi(acc.player_id, acc.kid, code);
    if (res.status === 'STOPPED') break;

    if (res.status === 'SUCCESS' || res.status === 'CLAIMED') {
      if (res.status === 'SUCCESS') success++;
      if (res.status === 'CLAIMED') claimed++;
      markRedeemed(code, acc.player_id);
    } else {
      other++;
      markError(code, acc.player_id);
      erroredMap.set(`${acc.player_id} (State #${acc.kid})`, res.msg);
    }

    log(`  ${acc.player_id}  ${res.status}: ${res.msg}`);
    const percentage = Math.round(((i + 1) / todo.length) * 100);
    document.getElementById('progressBarFill').style.width = percentage + '%';
    document.getElementById('tvProgress').textContent = `${i + 1} / ${todo.length}`;

    if (res.status === 'EXPIRED') {
      markExpired(code);
      log(`Code ${code} has expired - stopping code.`);
      break;
    }

    await new Promise(r => setTimeout(r, 1000));
  }
  log(`Summary for ${code}: ${success} success, ${claimed} claimed, ${other} other`);
}

// API Signing and POST request
async function redeemApi(playerId, kid, code) {
  const time = Math.floor(Date.now() / 1000).toString();
  const salt = "tB87#kPtkxqOS2";
  const params = { cdk: code.trim(), fid: playerId, kid: kid, time: time };

  // Sort keys A-Z and sign
  const sortedKeys = Object.keys(params).sort();
  const rawSig = sortedKeys.map(k => `${k}=${params[k]}`).join('&') + salt;
  const sign = md5(rawSig);

  const bodyData = new URLSearchParams({ ...params, sign: sign });

  try {
    const res = await fetch('https://wos-giftcode-api.centurygame.com/api/gift_code', {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body: bodyData
    });

    const data = await res.json();
    const statusCode = data.code !== undefined ? data.code : -1;
    const rawMsg = (data.msg || data.message || 'Unknown response').toUpperCase();

    if (statusCode === 0 || rawMsg.includes('SUCCESS')) return { status: 'SUCCESS', msg: 'Reward sent to in-game mail.' };
    if (rawMsg.includes('RECEIVED') || rawMsg.includes('CLAIMED')) return { status: 'CLAIMED', msg: 'Already claimed.' };
    if (rawMsg.includes('EXPIRED') || rawMsg.includes('TIME ERROR')) return { status: 'EXPIRED', msg: 'Code has expired.' };
    return { status: 'FAILED', msg: rawMsg };
  } catch (err) {
    return { status: 'ERROR', msg: 'Network / CORS request error.' };
  }
}
