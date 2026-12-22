/**
 * IR Wazifa Library — আপগ্রেডেড গুগল অ্যাপস স্ক্রিপ্ট (Code.gs)
 *
 * এই স্ক্রিপ্টে যা যা আছে:
 * ১. Feedback শিট — আগের হুবহু ৯টি কলাম বজায় রেখে ফিডব্যাক ও রেটিং জমা হবে।
 * ২. Users শিট — সব ইউজারের নাম, ফোন, ইমেইল, জেলা, থানা, লেভেল, আমল ও কুইজ স্কোর জমা/আপডেট হবে।
 * ৩. Leaderboard — অ্যাপের ভেতরে লাইভ লিডারবোর্ড দেখাবে।
 * ৪. sendMonthlyDuaEmails — প্রতি মাসের ১ তারিখে স্বয়ংক্রিয়ভাবে যার যার আমল/লেভেল অনুযায়ী
 *    ব্যক্তিগতকৃত দোয়া ও মোটিভেশনাল ইমেইল পাঠাবে (বেশি আমলকারীদের বিশেষ মোবারকবাদ এবং
 *    কম আমলকারীদের মায়াবী উৎসাহ ও বরকতের দোয়া)।
 */

var SHEET_FEEDBACK = 'Feedback';
var SHEET_USERS = 'Users';
var SHEET_MONTHLY = 'MonthlyHistory';

function getOrCreateSheet(name, headers) {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = ss.getSheetByName(name);
  if (!sheet) {
    sheet = ss.insertSheet(name);
    if (headers && headers.length > 0) {
      sheet.appendRow(headers);
      sheet.getRange(1, 1, 1, headers.length).setFontWeight('bold');
    }
  } else if (sheet.getLastRow() === 0 && headers && headers.length > 0) {
    sheet.appendRow(headers);
    sheet.getRange(1, 1, 1, headers.length).setFontWeight('bold');
  }
  return sheet;
}

function getUsersSheet() {
  return getOrCreateSheet(SHEET_USERS, [
    'deviceId',
    'name',
    'phone',
    'email',
    'district',
    'thana',
    'districtThana',
    'genderMode',
    'level',
    'totalAmalScore',
    'streakDays',
    'todayScore',
    'quizBestScore',
    'quizTotalAnswered',
    'quizTotalCorrect',
    'consentAccepted',
    'appVersion',
    'versionCode',
    'firstSeen',
    'lastActive'
  ]);
}

function getFeedbackSheet() {
  return getOrCreateSheet(SHEET_FEEDBACK, [
    'timestamp',
    'rating',
    'category',
    'name',
    'comment',
    'city',
    'accountStatus',
    'appVersion',
    'versionCode'
  ]);
}

function jsonResponse(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function valOrEmpty(v) {
  return (v !== undefined && v !== null) ? v : '';
}

function findUserRowIndex(sheet, deviceId, email) {
  var lastRow = sheet.getLastRow();
  if (lastRow < 2) return -1;
  var targetEmail = String(email || '').trim().toLowerCase();
  var targetId = String(deviceId || '').trim();
  // Read deviceId (col 1) through email (col 4) in a single batch call
  var cols = sheet.getRange(2, 1, lastRow - 1, 4).getValues();
  // 1) Match by lowercased email first (prevents duplicates after app reinstall/update!)
  if (targetEmail && targetEmail.indexOf('@') !== -1) {
    for (var eIdx = 0; eIdx < cols.length; eIdx++) {
      var rowEmail = String(cols[eIdx][3] || '').trim().toLowerCase();
      if (rowEmail && rowEmail === targetEmail) {
        return eIdx + 2;
      }
    }
  }
  // 2) Fall back to deviceId
  if (targetId) {
    for (var i = 0; i < cols.length; i++) {
      if (String(cols[i][0] || '').trim() === targetId) {
        return i + 2;
      }
    }
  }
  return -1;
}

function upsertUser(data) {
  var sheet = getUsersSheet();
  var now = valOrEmpty(data.timestamp) || new Date().toISOString();
  var deviceId = String(valOrEmpty(data.deviceId)).trim();
  var normalizedEmail = String(valOrEmpty(data.email)).trim().toLowerCase();
  if (!deviceId && !normalizedEmail) return;

  var rowIdx = findUserRowIndex(sheet, deviceId, normalizedEmail);
  if (rowIdx === -1) {
    sheet.appendRow([
      deviceId,
      valOrEmpty(data.name) || 'অতিথি',
      valOrEmpty(data.phone),
      normalizedEmail,
      valOrEmpty(data.district),
      valOrEmpty(data.thana),
      valOrEmpty(data.districtThana),
      valOrEmpty(data.genderMode),
      valOrEmpty(data.level) || 'লেভেল ১ (মুবতাদী)',
      Number(data.totalAmalScore || 0),
      Number(data.streakDays || 0),
      Number(data.todayScore || 0),
      Number(data.quizBestScore || 0),
      Number(data.quizTotalAnswered || 0),
      Number(data.quizTotalCorrect || 0),
      data.consentAccepted ? 'YES' : 'NO',
      valOrEmpty(data.appVersion),
      valOrEmpty(data.versionCode),
      now,
      now
    ]);
  } else {
    var existing = sheet.getRange(rowIdx, 1, 1, 20).getValues()[0];
    if (deviceId) existing[0] = deviceId;
    if (data.name) existing[1] = data.name;
    if (data.phone) existing[2] = data.phone;
    if (normalizedEmail) existing[3] = normalizedEmail;
    if (data.district && data.district !== 'অনির্দিষ্ট') existing[4] = data.district;
    if (data.thana) existing[5] = data.thana;
    if (data.districtThana && String(data.districtThana).indexOf('অনির্দিষ্ট') === -1) existing[6] = data.districtThana;
    if (data.genderMode) existing[7] = data.genderMode;
    if (data.level) existing[8] = data.level;
    if (data.totalAmalScore !== undefined) existing[9] = Number(data.totalAmalScore || existing[9] || 0);
    if (data.streakDays !== undefined) existing[10] = Number(data.streakDays || existing[10] || 0);
    if (data.todayScore !== undefined) existing[11] = Number(data.todayScore || existing[11] || 0);
    if (data.quizBestScore !== undefined) existing[12] = Math.max(Number(existing[12] || 0), Number(data.quizBestScore || 0));
    if (data.quizTotalAnswered !== undefined) existing[13] = Math.max(Number(existing[13] || 0), Number(data.quizTotalAnswered || 0));
    if (data.quizTotalCorrect !== undefined) existing[14] = Math.max(Number(existing[14] || 0), Number(data.quizTotalCorrect || 0));
    if (data.consentAccepted !== undefined) existing[15] = data.consentAccepted ? 'YES' : existing[15];
    if (data.appVersion) existing[16] = data.appVersion;
    if (data.versionCode) existing[17] = data.versionCode;
    existing[19] = now;
    sheet.getRange(rowIdx, 1, 1, 20).setValues([existing]);
  }
}

function doPost(e) {
  try {
    var rawData = (e && e.postData && e.postData.contents) ? e.postData.contents : '{}';
    var data = JSON.parse(rawData);
    var eventType = String(data.eventType || '').trim();

    if (eventType === 'user_register' || eventType === 'amal_update' || eventType === 'quiz_update') {
      upsertUser(data);
      return jsonResponse({ status: 'ok', eventType: eventType });
    }

    // Default: Rating & Feedback submission (exact 9 columns preserved)
    var sheet = getFeedbackSheet();
    var row = [
      valOrEmpty(data.timestamp),
      valOrEmpty(data.rating),
      valOrEmpty(data.category),
      valOrEmpty(data.name),
      valOrEmpty(data.comment),
      valOrEmpty(data.city),
      valOrEmpty(data.accountStatus),
      valOrEmpty(data.appVersion),
      valOrEmpty(data.versionCode)
    ];
    sheet.appendRow(row);
    return jsonResponse({ status: 'ok', eventType: 'feedback' });
  } catch (err) {
    return jsonResponse({ status: 'error', message: String(err) });
  }
}

function doGet(e) {
  try {
    var action = (e && e.parameter && e.parameter.action) ? String(e.parameter.action) : '';
    if (action !== 'leaderboard') {
      return jsonResponse({ status: 'ok', service: 'IR Wazifa Library Analytics' });
    }

    var sheet = getUsersSheet();
    var lastRow = sheet.getLastRow();
    if (lastRow < 2) {
      return jsonResponse({ status: 'ok', quizTop: [], amalTop: [] });
    }
    var values = sheet.getRange(2, 1, lastRow - 1, 20).getValues();
    var users = values.map(function (r) {
      return {
        name: String(r[1] || 'অতিথি'),
        districtThana: String(r[6] || ''),
        amalScore: Number(r[9] || 0),
        streakDays: Number(r[10] || 0),
        quizBest: Number(r[12] || 0),
        quizCorrect: Number(r[14] || 0)
      };
    });

    var amalTop = users.slice().sort(function (a, b) {
      return b.amalScore - a.amalScore || b.streakDays - a.streakDays;
    }).slice(0, 20).map(function (u) {
      return {
        name: u.name,
        districtThana: u.districtThana,
        primaryScore: u.amalScore,
        secondaryScore: u.streakDays
      };
    });

    var quizTop = users.slice().sort(function (a, b) {
      return b.quizBest - a.quizBest || b.quizCorrect - a.quizCorrect;
    }).slice(0, 20).map(function (u) {
      return {
        name: u.name,
        districtThana: u.districtThana,
        primaryScore: u.quizBest,
        secondaryScore: u.quizCorrect
      };
    });

    return jsonResponse({ status: 'ok', quizTop: quizTop, amalTop: amalTop });
  } catch (err) {
    return jsonResponse({ status: 'error', message: String(err) });
  }
}

/**
 * স্বয়ংক্রিয় মাসিক দোয়া ও র‍্যাংক ইমেইল
 * যাদের আমল বেশি তাদের বিশেষ মোবারকবাদ ও উৎসাহ দেওয়া হবে,
 * যাদের আমল কম তাদের মায়াবী অনুপ্রেরণা ও বরকতের দোয়া পাঠানো হবে।
 */
function sendMonthlyDuaEmails() {
  var sheet = getUsersSheet();
  var lastRow = sheet.getLastRow();
  if (lastRow < 2) return;

  var rows = sheet.getRange(2, 1, lastRow - 1, 20).getValues();
  var ranked = rows.map(function (r) {
    return {
      name: String(r[1] || 'সম্মানিত পাঠক').trim(),
      email: String(r[3] || '').trim(),
      districtThana: String(r[6] || '').trim(),
      level: String(r[8] || 'লেভেল ১ (মুবতাদী)').trim(),
      amalScore: Number(r[9] || 0),
      streakDays: Number(r[10] || 0),
      quizBest: Number(r[12] || 0),
      consent: String(r[15] || '').toUpperCase() === 'YES'
    };
  }).sort(function (a, b) {
    return b.amalScore - a.amalScore || b.streakDays - a.streakDays;
  });

  var monthLabel = Utilities.formatDate(new Date(), 'Asia/Dhaka', 'MMMM yyyy');
  var historySheet = getOrCreateSheet(SHEET_MONTHLY, ['month', 'rank', 'name', 'email', 'districtThana', 'level', 'amalScore', 'streakDays', 'status']);

  for (var i = 0; i < ranked.length; i++) {
    var u = ranked[i];
    var rank = i + 1;
    if (!u.consent || !u.email || u.email.indexOf('@') === -1) continue;

    var isTopAchiever = (rank <= 5) || (u.amalScore >= 250);
    var isModerateAchiever = (!isTopAchiever) && (u.amalScore >= 60);

    var subject = isTopAchiever
      ? '🌟 মোবারকবাদ ' + u.name + '! আপনার মাসিক আমল র‍্যাংক #' + rank + ' ও বিশেষ দোয়া (' + monthLabel + ')'
      : '🌙 ' + u.name + ' — আপনার মাসিক আমল অগ্রগতি ও নেক দোয়া (' + monthLabel + ')';

    var performanceMessage = '';
    var specificDua = '';

    if (isTopAchiever) {
      performanceMessage = '<p style="font-size:15px;color:#065f46;background:#d1fae5;padding:12px;border-radius:8px;">'
        + '<strong>মাশাআল্লাহ!</strong> বিগত মাসে আপনার নিয়মিত আমল, নামায ও ইলম চর্চার ধারাবাহিকতা ছিল অত্যন্ত প্রশংসনীয়। আপনি কমিউনিটির শীর্ষ স্থানধারীদের মধ্যে অবস্থান অর্জন করেছেন।'
        + '</p>';
      specificDua = '<p>হুযূর পুরনূর صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَসَلَّمَ-এর ওসীলায় মহান রব আপনাকে সবসময় এমন নেক কাজে অগ্রগামী রাখুন, আপনার আমলে ইখলাস ও নূর বৃদ্ধি করুন এবং এই আমলকে দুনিয়া ও আখিরাতের নাজাতের স্থায়ী ওসীলা বানিয়ে দিন।</p>';
    } else if (isModerateAchiever) {
      performanceMessage = '<p style="font-size:15px;color:#1e40af;background:#dbeafe;padding:12px;border-radius:8px;">'
        + '<strong>আলহামদুলিল্লাহ!</strong> বিগত মাসে আপনার নেক আমলের প্রচেষ্টা অনেক সুন্দর ছিল। নিয়মিত অধ্যবসায় থাকলে ইনশাআল্লাহ আগামী মাসে আপনি আরও উচ্চতর লেভেলে পৌঁছাতে পারবেন।'
        + '</p>';
      specificDua = '<p>মহান আল্লাহ তা‘আলা আপনার পদক্ষেপে বরকত দিন, শয়তানের ধোঁকা ও অলসতা থেকে হেফাজত করে প্রতিদিনের ফরজ নামায ও সুন্নাত পালনে আরও দৃঢ়তা ও ভালোবাসা নসীব করুন।</p>';
    } else {
      performanceMessage = '<p style="font-size:15px;color:#92400e;background:#fef3c7;padding:12px;border-radius:8px;">'
        + '<strong>আল্লাহ আপনার নিয়ত কবুল করুন!</strong> ব্যস্ততা বা সমস্যার কারণে হয়তো বিগত মাসে অনেক আমল ছুটে গিয়েছে, কিন্তু আল্লাহর দরবারে বান্দার আন্তরিক ইচ্ছাই সবচেয়ে মূল্যবান। দ্বীনের পথে ছোট পদক্ষেপও মহান আল্লাহর কাছে অনেক বড়।'
        + '</p>';
      specificDua = '<p>দয়ালু আল্লাহ আপনার সকল ক্লান্তি ও ব্যস্ততা দূর করে নতুন এই মাসে সহজভাবে পাঁচ ওয়াক্ত নামায, যিকির ও ওযীফা পালনের তাওফিক দান করুন; আপনার ঘরে রহমত ও মানসিক প্রশান্তি বর্ষণ করুন।</p>';
    }

    var htmlBody = ''
      + '<div style="font-family:Arial,sans-serif;line-height:1.8;color:#111827;max-width:600px;margin:auto;padding:24px;border:1px solid #e5e7eb;border-radius:14px;background:#ffffff;">'
      + '<h2 style="color:#065f46;margin-top:0;">আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ, ' + u.name + '!</h2>'
      + '<p><strong>IR Wazifa Library</strong> পরিবারের পক্ষ থেকে <strong>' + monthLabel + '</strong> মাসের শুভেচ্ছা ও আন্তরিক সালাম গ্রহণ করুন।</p>'
      + performanceMessage
      + '<div style="background:#f9fafb;padding:16px;border-radius:10px;border:1px solid #e5e7eb;margin:18px 0;">'
      + '<p style="margin:4px 0;"><strong>🏆 বর্তমান র‍্যাংক:</strong> #' + rank + '</p>'
      + '<p style="margin:4px 0;"><strong>✨ আপনার লেভেল:</strong> ' + u.level + '</p>'
      + '<p style="margin:4px 0;"><strong>📿 আমল স্কোর:</strong> ' + u.amalScore + ' পয়েন্ট' + (u.streakDays > 0 ? ' • <strong>স্ট্রিক:</strong> ' + u.streakDays + ' দিন' : '') + '</p>'
      + (u.quizBest > 0 ? '<p style="margin:4px 0;"><strong>📚 কুইজ স্কোর:</strong> ' + u.quizBest + '</p>' : '')
      + (u.districtThana ? '<p style="margin:4px 0;"><strong>📍 এলাকা:</strong> ' + u.districtThana + '</p>' : '')
      + '</div>'
      + '<div style="background:#fdf4ff;padding:14px;border-radius:10px;border-left:4px solid #a855f7;margin:18px 0;">'
      + '<h4 style="margin:0 0 6px 0;color:#6b21a8;">🤲 আপনার জন্য বিশেষ দোয়া:</h4>'
      + specificDua
      + '</div>'
      + '<p style="margin-top:24px;">ধন্যবাদান্তে,<br/><strong>IR Wazifa Library</strong></p>'
      + '<p style="font-size:11px;color:#9ca3af;margin-top:20px;border-top:1px solid #f3f4f6;padding-top:10px;">এটি একটি স্বয়ংক্রিয় মাসিক বার্তা (no-reply)। অনুগ্রহ করে এতে উত্তর পাঠাবেন না।</p>'
      + '</div>';

    var status = 'SENT';
    try {
      MailApp.sendEmail({
        to: u.email,
        subject: subject,
        htmlBody: htmlBody,
        name: 'IR Wazifa Library',
        noReply: true
      });
    } catch (mailErr) {
      status = 'ERR: ' + String(mailErr);
    }
    historySheet.appendRow([monthLabel, rank, u.name, u.email, u.districtThana, u.level, u.amalScore, u.streakDays, status]);
  }
}
