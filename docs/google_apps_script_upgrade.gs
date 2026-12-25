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
var SHEET_CUSTOM_QUIZZES = 'CustomQuizzes';
var SHEET_QUIZ_SUBMISSIONS = 'QuizSubmissions';
var SHEET_NOTICES = 'AdminNotices';
var ADMIN_EMAIL = 'irimranraza2006@gmail.com';

function getAdminNoticesSheet() {
  return getOrCreateSheet(SHEET_NOTICES, ['id', 'title', 'body', 'category', 'active', 'createdBy', 'createdAt']);
}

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
    'lastActive',
    'weeklyScore',
    'monthlyScore',
    'lastAmalDate',
    'lastMonthKey'
  ]);
}

function getCustomQuizzesSheet() {
  return getOrCreateSheet(SHEET_CUSTOM_QUIZZES, [
    'id', 'dateKey', 'topic', 'question', 'optionsJson', 'correctIndex', 'explanation', 'createdBy', 'createdAt'
  ]);
}

function getQuizSubmissionsSheet() {
  return getOrCreateSheet(SHEET_QUIZ_SUBMISSIONS, [
    'timestamp', 'deviceId', 'name', 'email', 'districtThana', 'quizDate', 'score', 'totalQuestions', 'answersSummary'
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
      now,
      Number(data.weeklyScore || 0),
      Number(data.monthlyScore || 0),
      String(data.todayKey || Utilities.formatDate(new Date(), 'Asia/Dhaka', 'yyyy-MM-dd')),
      String(data.monthKey || Utilities.formatDate(new Date(), 'Asia/Dhaka', 'yyyy-MM'))
    ]);
  } else {
    var existing = sheet.getRange(rowIdx, 1, 1, 24).getValues()[0];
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
    if (data.weeklyScore !== undefined) existing[20] = Number(data.weeklyScore || 0);
    if (data.monthlyScore !== undefined) existing[21] = Number(data.monthlyScore || 0);
    if (data.todayScore !== undefined) {
      existing[22] = Utilities.formatDate(new Date(), 'Asia/Dhaka', 'yyyy-MM-dd');
      existing[23] = Utilities.formatDate(new Date(), 'Asia/Dhaka', 'yyyy-MM');
    }
    sheet.getRange(rowIdx, 1, 1, 24).setValues([existing]);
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

    if (eventType === 'quiz_submission') {
      var subSheet = getQuizSubmissionsSheet();
      subSheet.appendRow([
        valOrEmpty(data.timestamp) || new Date().toISOString(),
        valOrEmpty(data.deviceId),
        valOrEmpty(data.name) || 'অতিথি',
        String(valOrEmpty(data.email)).trim().toLowerCase(),
        valOrEmpty(data.districtThana),
        valOrEmpty(data.quizDate),
        Number(data.score || 0),
        Number(data.totalQuestions || 0),
        valOrEmpty(data.answersSummary)
      ]);
      return jsonResponse({ status: 'ok', eventType: 'quiz_submission' });
    }

    if (eventType === 'admin_quiz_create') {
      var reqAdmin = String(valOrEmpty(data.adminEmail)).trim().toLowerCase();
      if (reqAdmin !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var qSheet = getCustomQuizzesSheet();
      qSheet.appendRow([
        valOrEmpty(data.id) || ('adm_' + new Date().getTime()),
        valOrEmpty(data.dateKey),
        valOrEmpty(data.topic) || 'দৈনিক কুইজ',
        valOrEmpty(data.question),
        JSON.stringify(data.options || []),
        Number(data.correctIndex || 0),
        valOrEmpty(data.explanation),
        reqAdmin,
        valOrEmpty(data.timestamp) || new Date().toISOString()
      ]);
      return jsonResponse({ status: 'ok', eventType: 'admin_quiz_create' });
    }

    if (eventType === 'admin_quiz_delete') {
      var delAdmin = String(valOrEmpty(data.adminEmail)).trim().toLowerCase();
      if (delAdmin !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var targetQid = String(valOrEmpty(data.id)).trim();
      var dqSheet = getCustomQuizzesSheet();
      var qLast = dqSheet.getLastRow();
      if (qLast >= 2) {
        var qIds = dqSheet.getRange(2, 1, qLast - 1, 1).getValues();
        for (var qIdx = qIds.length - 1; qIdx >= 0; qIdx--) {
          if (String(qIds[qIdx][0]).trim() === targetQid) {
            dqSheet.deleteRow(qIdx + 2);
          }
        }
      }
      return jsonResponse({ status: 'ok', eventType: 'admin_quiz_delete' });
    }

    if (eventType === 'admin_notice_create') {
      var nAdmin = String(valOrEmpty(data.adminEmail)).trim().toLowerCase();
      if (nAdmin !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var nSheet = getAdminNoticesSheet();
      var nLast = nSheet.getLastRow();
      if (nLast >= 2) {
        var activeCol = nSheet.getRange(2, 5, nLast - 1, 1).getValues();
        for (var i = 0; i < activeCol.length; i++) {
          activeCol[i][0] = 'false';
        }
        nSheet.getRange(2, 5, nLast - 1, 1).setValues(activeCol);
      }
      var nId = String(valOrEmpty(data.id) || ('notice_' + new Date().getTime()));
      nSheet.appendRow([
        nId,
        valOrEmpty(data.title),
        valOrEmpty(data.body),
        valOrEmpty(data.category) || 'সাধারণ নোটিশ',
        'true',
        nAdmin,
        valOrEmpty(data.timestamp) || new Date().toISOString()
      ]);
      return jsonResponse({ status: 'ok', eventType: 'admin_notice_create', id: nId });
    }

    if (eventType === 'admin_notice_clear') {
      var cAdmin = String(valOrEmpty(data.adminEmail)).trim().toLowerCase();
      if (cAdmin !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var cSheet = getAdminNoticesSheet();
      var cLast = cSheet.getLastRow();
      if (cLast >= 2) {
        var cCol = cSheet.getRange(2, 5, cLast - 1, 1).getValues();
        for (var j = 0; j < cCol.length; j++) {
          cCol[j][0] = 'false';
        }
        cSheet.getRange(2, 5, cLast - 1, 1).setValues(cCol);
      }
      return jsonResponse({ status: 'ok', eventType: 'admin_notice_clear' });
    }

    // Default: Rating & Feedback / Book Error Report submission (exact 9 columns preserved)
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
    return jsonResponse({ status: 'ok', eventType: eventType || 'feedback' });
  } catch (err) {
    return jsonResponse({ status: 'error', message: String(err) });
  }
}

function doGet(e) {
  try {
    var action = (e && e.parameter && e.parameter.action) ? String(e.parameter.action) : '';
    if (action === 'notice') {
      var ntSheet = getAdminNoticesSheet();
      var ntLast = ntSheet.getLastRow();
      if (ntLast < 2) return jsonResponse({ status: 'ok', notice: null });
      var ntRows = ntSheet.getRange(2, 1, ntLast - 1, 7).getValues();
      for (var k = ntRows.length - 1; k >= 0; k--) {
        if (String(ntRows[k][4]).toLowerCase() === 'true') {
          return jsonResponse({
            status: 'ok',
            notice: {
              id: String(ntRows[k][0] || ''),
              title: String(ntRows[k][1] || ''),
              body: String(ntRows[k][2] || ''),
              category: String(ntRows[k][3] || ''),
              createdBy: String(ntRows[k][5] || ''),
              createdAt: String(ntRows[k][6] || '')
            }
          });
        }
      }
      return jsonResponse({ status: 'ok', notice: null });
    }
    if (action === 'quizzes') {
      var qzSheet = getCustomQuizzesSheet();
      var qzLast = qzSheet.getLastRow();
      if (qzLast < 2) return jsonResponse({ status: 'ok', quizzes: [] });
      var qzRows = qzSheet.getRange(2, 1, qzLast - 1, 9).getValues();
      var quizzes = qzRows.map(function (r) {
        var opts = [];
        try { opts = JSON.parse(String(r[4] || '[]')); } catch (ignore) {}
        return {
          id: String(r[0] || ''),
          dateKey: String(r[1] || ''),
          topic: String(r[2] || 'দৈনিক কুইজ'),
          question: String(r[3] || ''),
          options: opts,
          correctIndex: Number(r[5] || 0),
          explanation: String(r[6] || ''),
          createdBy: String(r[7] || ''),
          createdAt: String(r[8] || '')
        };
      }).reverse();
      return jsonResponse({ status: 'ok', quizzes: quizzes });
    }

    if (action === 'quiz_submissions') {
      var checkEmail = (e && e.parameter && e.parameter.adminEmail) ? String(e.parameter.adminEmail).trim().toLowerCase() : '';
      if (checkEmail !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var sbSheet = getQuizSubmissionsSheet();
      var sbLast = sbSheet.getLastRow();
      if (sbLast < 2) return jsonResponse({ status: 'ok', submissions: [] });
      var sbRows = sbSheet.getRange(2, 1, sbLast - 1, 9).getValues();
      var submissions = sbRows.map(function (r) {
        return {
          timestamp: String(r[0] || ''),
          name: String(r[2] || 'অতিথি'),
          email: String(r[3] || ''),
          districtThana: String(r[4] || ''),
          quizDate: String(r[5] || ''),
          score: Number(r[6] || 0),
          totalQuestions: Number(r[7] || 0),
          answersSummary: String(r[8] || '')
        };
      }).reverse().slice(0, 150);
      return jsonResponse({ status: 'ok', submissions: submissions });
    }

    if (action === 'feedback_reports') {
      var fbAdmin = (e && e.parameter && e.parameter.adminEmail) ? String(e.parameter.adminEmail).trim().toLowerCase() : '';
      if (fbAdmin !== ADMIN_EMAIL) {
        return jsonResponse({ status: 'error', message: 'unauthorized' });
      }
      var fbSheet = getFeedbackSheet();
      var fbLast = fbSheet.getLastRow();
      if (fbLast < 2) return jsonResponse({ status: 'ok', reports: [] });
      var fbRows = fbSheet.getRange(2, 1, fbLast - 1, 9).getValues();
      var reports = fbRows.map(function (r) {
        return {
          timestamp: String(r[0] || ''),
          rating: Number(r[1] || 0),
          category: String(r[2] || ''),
          name: String(r[3] || 'অতিথি'),
          comment: String(r[4] || ''),
          city: String(r[5] || ''),
          accountStatus: String(r[6] || ''),
          appVersion: String(r[7] || '')
        };
      }).reverse().slice(0, 150);
      return jsonResponse({ status: 'ok', reports: reports });
    }

    if (action !== 'leaderboard') {
      return jsonResponse({ status: 'ok', service: 'IR Wazifa Library Analytics' });
    }

    var sheet = getUsersSheet();
    var lastRow = sheet.getLastRow();
    if (lastRow < 2) {
      return jsonResponse({ status: 'ok', quizTop: [], amalTop: [], amalDailyTop: [], amalWeeklyTop: [], amalMonthlyTop: [] });
    }
    var values = sheet.getRange(2, 1, lastRow - 1, 24).getValues();
    var users = values.map(function (r) {
      return {
        name: String(r[1] || 'অতিথি'),
        districtThana: String(r[6] || ''),
        amalScore: Number(r[9] || 0),
        streakDays: Number(r[10] || 0),
        todayScore: Number(r[11] || 0),
        quizBest: Number(r[12] || 0),
        quizCorrect: Number(r[14] || 0),
        weeklyScore: Number(r[20] || 0),
        monthlyScore: Number(r[21] || 0)
      };
    });

    var amalTop = users.slice().sort(function (a, b) {
      return b.amalScore - a.amalScore || b.streakDays - a.streakDays;
    }).slice(0, 20).map(function (u) {
      return { name: u.name, districtThana: u.districtThana, primaryScore: u.amalScore, secondaryScore: u.streakDays };
    });

    var amalDailyTop = users.slice().sort(function (a, b) {
      return b.todayScore - a.todayScore || b.streakDays - a.streakDays;
    }).slice(0, 20).map(function (u) {
      return { name: u.name, districtThana: u.districtThana, primaryScore: u.todayScore, secondaryScore: u.streakDays };
    });

    var amalWeeklyTop = users.slice().sort(function (a, b) {
      return b.weeklyScore - a.weeklyScore || b.streakDays - a.streakDays;
    }).slice(0, 20).map(function (u) {
      return { name: u.name, districtThana: u.districtThana, primaryScore: u.weeklyScore, secondaryScore: u.streakDays };
    });

    var amalMonthlyTop = users.slice().sort(function (a, b) {
      return b.monthlyScore - a.monthlyScore || b.streakDays - a.streakDays;
    }).slice(0, 20).map(function (u) {
      return { name: u.name, districtThana: u.districtThana, primaryScore: u.monthlyScore, secondaryScore: u.streakDays };
    });

    var quizTop = users.slice().sort(function (a, b) {
      return b.quizBest - a.quizBest || b.quizCorrect - a.quizCorrect;
    }).slice(0, 20).map(function (u) {
      return { name: u.name, districtThana: u.districtThana, primaryScore: u.quizBest, secondaryScore: u.quizCorrect };
    });

    return jsonResponse({
      status: 'ok',
      quizTop: quizTop,
      amalTop: amalTop,
      amalDailyTop: amalDailyTop,
      amalWeeklyTop: amalWeeklyTop,
      amalMonthlyTop: amalMonthlyTop
    });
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
