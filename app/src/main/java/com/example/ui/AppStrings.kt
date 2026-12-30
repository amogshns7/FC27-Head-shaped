package com.example.ui

import android.content.Context

/**
 * Small, centralized UI dictionary. Keep keys stable; never translate team/player proper names.
 * Locale is stored by SettingsScreen and applied by MainActivity.
 */
object AppStrings {
  private val translations = mapOf(
    "fa" to mapOf(
      "kick_off" to "شروع بازی", "quick_match" to "بازی سریع • ۱ به ۱ / ۲ به ۲",
      "career" to "حالت مربیگری", "continue_season" to "ادامه فصل", "manage_club" to "مدیریت باشگاه",
      "tournament" to "مسابقات", "global_competitions" to "۸ رقابت بین‌المللی",
      "champions_league" to "لیگ قهرمانان", "elite_cup" to "جام برترین‌های اروپا",
      "league_mode" to "حالت لیگ", "full_season" to "جدول کامل فصل",
      "world_cup" to "جام جهانی", "national_teams" to "۱۶ تیم ملی",
      "training" to "حالت تمرین", "training_subtitle" to "تمرین‌ها، هدف‌گیری و پنالتی",
      "custom_match" to "بازی سفارشی", "physics_lab" to "آزمایشگاه قوانین و فیزیک",
      "settings" to "تنظیمات", "audio_controls_saves" to "صدا، کنترل‌ها و ذخیره‌ها",
      "trophies" to "جام‌ها"
    ),
    "en" to mapOf(
      "kick_off" to "KICK OFF", "quick_match" to "Quick Match • 1v1 / 2v2",
      "career" to "CAREER MODE", "continue_season" to "Continue Season", "manage_club" to "Manage a Club",
      "tournament" to "TOURNAMENT", "global_competitions" to "8 Global Competitions",
      "champions_league" to "CHAMPIONS LEAGUE", "elite_cup" to "Europe's Elite Cup",
      "league_mode" to "LEAGUE MODE", "full_season" to "Full Season Table",
      "world_cup" to "WORLD CUP", "national_teams" to "16 National Teams",
      "training" to "TRAINING MODE", "training_subtitle" to "Drills, Targets & PKs",
      "custom_match" to "CUSTOM MATCH", "physics_lab" to "Physics & Rules Lab",
      "settings" to "SETTINGS", "audio_controls_saves" to "Audio, Controls & Saves",
      "trophies" to "TROPHIES"
    ),
    "nl" to mapOf(
      "kick_off" to "AFTRAP", "quick_match" to "Snelle wedstrijd • 1 tegen 1 / 2 tegen 2",
      "career" to "CARRIÈREMODUS", "continue_season" to "Seizoen voortzetten", "manage_club" to "Club beheren",
      "tournament" to "TOERNOOI", "global_competitions" to "8 internationale competities",
      "champions_league" to "CHAMPIONS LEAGUE", "elite_cup" to "Europa's topbeker",
      "league_mode" to "COMPETITIEMODUS", "full_season" to "Volledige seizoentabel",
      "world_cup" to "WERELDBEKER", "national_teams" to "16 nationale teams",
      "training" to "TRAININGSMODUS", "training_subtitle" to "Oefeningen, doelen en penalty's",
      "custom_match" to "AANGEPASTE WEDSTRIJD", "physics_lab" to "Fysica- en regeltest",
      "settings" to "INSTELLINGEN", "audio_controls_saves" to "Geluid, bediening en opslag",
      "trophies" to "PRIJZEN"
    ),
    "ar" to mapOf(
      "kick_off" to "ابدأ المباراة", "quick_match" to "مباراة سريعة • ١ ضد ١ / ٢ ضد ٢",
      "career" to "نمط المسيرة", "continue_season" to "متابعة الموسم", "manage_club" to "إدارة نادٍ",
      "tournament" to "البطولة", "global_competitions" to "٨ بطولات عالمية",
      "champions_league" to "دوري أبطال أوروبا", "elite_cup" to "كأس نخبة أوروبا",
      "league_mode" to "نمط الدوري", "full_season" to "جدول الموسم الكامل",
      "world_cup" to "كأس العالم", "national_teams" to "١٦ منتخباً وطنياً",
      "training" to "نمط التدريب", "training_subtitle" to "تدريبات وأهداف وركلات جزاء",
      "custom_match" to "مباراة مخصصة", "physics_lab" to "مختبر الفيزياء والقواعد",
      "settings" to "الإعدادات", "audio_controls_saves" to "الصوت والتحكم والحفظ",
      "trophies" to "الكؤوس"
    ),
    "es" to mapOf(
      "kick_off" to "JUGAR", "quick_match" to "Partido rápido • 1 contra 1 / 2 contra 2",
      "career" to "MODO CARRERA", "continue_season" to "Continuar temporada", "manage_club" to "Gestionar club",
      "tournament" to "TORNEO", "global_competitions" to "8 competiciones globales",
      "champions_league" to "LIGA DE CAMPEONES", "elite_cup" to "La élite de Europa",
      "league_mode" to "MODO LIGA", "full_season" to "Tabla de temporada completa",
      "world_cup" to "COPA DEL MUNDO", "national_teams" to "16 selecciones nacionales",
      "training" to "MODO ENTRENAMIENTO", "training_subtitle" to "Ejercicios, objetivos y penaltis",
      "custom_match" to "PARTIDO PERSONALIZADO", "physics_lab" to "Laboratorio de física y reglas",
      "settings" to "AJUSTES", "audio_controls_saves" to "Sonido, controles y partidas",
      "trophies" to "TROFEOS"
    ),
    "fr" to mapOf(
      "kick_off" to "COUP D'ENVOI", "quick_match" to "Match rapide • 1 contre 1 / 2 contre 2",
      "career" to "MODE CARRIÈRE", "continue_season" to "Continuer la saison", "manage_club" to "Gérer un club",
      "tournament" to "TOURNOI", "global_competitions" to "8 compétitions mondiales",
      "champions_league" to "LIGUE DES CHAMPIONS", "elite_cup" to "La coupe d'élite européenne",
      "league_mode" to "MODE LIGUE", "full_season" to "Classement de la saison complète",
      "world_cup" to "COUPE DU MONDE", "national_teams" to "16 équipes nationales",
      "training" to "MODE ENTRAÎNEMENT", "training_subtitle" to "Exercices, cibles et penalties",
      "custom_match" to "MATCH PERSONNALISÉ", "physics_lab" to "Laboratoire de physique et règles",
      "settings" to "PARAMÈTRES", "audio_controls_saves" to "Audio, commandes et sauvegardes",
      "trophies" to "TROPHÉES"
    ),
    "de" to mapOf(
      "kick_off" to "ANSTOSS", "quick_match" to "Schnelles Spiel • 1 gegen 1 / 2 gegen 2",
      "career" to "KARRIEREMODUS", "continue_season" to "Saison fortsetzen", "manage_club" to "Verein verwalten",
      "tournament" to "TURNIER", "global_competitions" to "8 internationale Wettbewerbe",
      "champions_league" to "CHAMPIONS LEAGUE", "elite_cup" to "Europas Elitepokal",
      "league_mode" to "LIGAMODUS", "full_season" to "Vollständige Saisontabelle",
      "world_cup" to "WELTMEISTERSCHAFT", "national_teams" to "16 Nationalmannschaften",
      "training" to "TRAININGSMODUS", "training_subtitle" to "Übungen, Ziele und Elfmeter",
      "custom_match" to "BENUTZERDEFINIERTES SPIEL", "physics_lab" to "Physik- und Regel-Labor",
      "settings" to "EINSTELLUNGEN", "audio_controls_saves" to "Audio, Steuerung und Speicherstände",
      "trophies" to "POKALE"
    ),
    "pt" to mapOf(
      "kick_off" to "COMEÇAR", "quick_match" to "Jogo rápido • 1 contra 1 / 2 contra 2",
      "career" to "MODO CARREIRA", "continue_season" to "Continuar temporada", "manage_club" to "Gerir clube",
      "tournament" to "TORNEIO", "global_competitions" to "8 competições globais",
      "champions_league" to "LIGA DOS CAMPEÕES", "elite_cup" to "Taça de elite da Europa",
      "league_mode" to "MODO LIGA", "full_season" to "Classificação da época completa",
      "world_cup" to "CAMPEONATO DO MUNDO", "national_teams" to "16 seleções nacionais",
      "training" to "MODO DE TREINO", "training_subtitle" to "Exercícios, alvos e penáltis",
      "custom_match" to "JOGO PERSONALIZADO", "physics_lab" to "Laboratório de física e regras",
      "settings" to "DEFINIÇÕES", "audio_controls_saves" to "Áudio, controlos e gravações",
      "trophies" to "TROFÉUS"
    ),
    "tr" to mapOf(
      "kick_off" to "MAÇA BAŞLA", "quick_match" to "Hızlı maç • 1'e 1 / 2'ye 2",
      "career" to "KARİYER MODU", "continue_season" to "Sezona devam et", "manage_club" to "Kulübü yönet",
      "tournament" to "TURNUVA", "global_competitions" to "8 küresel turnuva",
      "champions_league" to "ŞAMPİYONLAR LİGİ", "elite_cup" to "Avrupa'nın elit kupası",
      "league_mode" to "LİG MODU", "full_season" to "Tam sezon tablosu",
      "world_cup" to "DÜNYA KUPASI", "national_teams" to "16 millî takım",
      "training" to "ANTRENMAN MODU", "training_subtitle" to "Çalışmalar, hedefler ve penaltılar",
      "custom_match" to "ÖZEL MAÇ", "physics_lab" to "Fizik ve kurallar laboratuvarı",
      "settings" to "AYARLAR", "audio_controls_saves" to "Ses, kontroller ve kayıtlar",
      "trophies" to "KUPALAR"
    ),
    "it" to mapOf(
      "kick_off" to "CALCIO D'INIZIO", "quick_match" to "Partita veloce • 1 contro 1 / 2 contro 2",
      "career" to "MODALITÀ CARRIERA", "continue_season" to "Continua stagione", "manage_club" to "Gestisci un club",
      "tournament" to "TORNEO", "global_competitions" to "8 competizioni globali",
      "champions_league" to "CHAMPIONS LEAGUE", "elite_cup" to "La coppa d'élite europea",
      "league_mode" to "MODALITÀ CAMPIONATO", "full_season" to "Classifica completa della stagione",
      "world_cup" to "COPPA DEL MONDO", "national_teams" to "16 nazionali",
      "training" to "MODALITÀ ALLENAMENTO", "training_subtitle" to "Esercizi, bersagli e rigori",
      "custom_match" to "PARTITA PERSONALIZZATA", "physics_lab" to "Laboratorio di fisica e regole",
      "settings" to "IMPOSTAZIONI", "audio_controls_saves" to "Audio, comandi e salvataggi",
      "trophies" to "TROFEI"
    ),
    "ja" to mapOf(
      "kick_off" to "キックオフ", "quick_match" to "クイックマッチ • 1対1 / 2対2",
      "career" to "キャリアモード", "continue_season" to "シーズンを続ける", "manage_club" to "クラブを管理",
      "tournament" to "トーナメント", "global_competitions" to "世界大会 8 種類",
      "champions_league" to "チャンピオンズリーグ", "elite_cup" to "欧州エリートカップ",
      "league_mode" to "リーグモード", "full_season" to "シーズン全順位表",
      "world_cup" to "ワールドカップ", "national_teams" to "16 の代表チーム",
      "training" to "トレーニングモード", "training_subtitle" to "練習、ターゲット、PK",
      "custom_match" to "カスタムマッチ", "physics_lab" to "物理とルールのラボ",
      "settings" to "設定", "audio_controls_saves" to "音声、操作、セーブデータ",
      "trophies" to "トロフィー"
    ),
    "zh" to mapOf(
      "kick_off" to "开始比赛", "quick_match" to "快速比赛 • 1对1 / 2对2",
      "career" to "生涯模式", "continue_season" to "继续赛季", "manage_club" to "管理俱乐部",
      "tournament" to "锦标赛", "global_competitions" to "8项全球赛事",
      "champions_league" to "欧洲冠军联赛", "elite_cup" to "欧洲精英杯",
      "league_mode" to "联赛模式", "full_season" to "完整赛季积分榜",
      "world_cup" to "世界杯", "national_teams" to "16支国家队",
      "training" to "训练模式", "training_subtitle" to "训练项目、目标与点球",
      "custom_match" to "自定义比赛", "physics_lab" to "物理与规则实验室",
      "settings" to "设置", "audio_controls_saves" to "音效、控制与存档",
      "trophies" to "奖杯"
    )
  )

  fun text(context: Context, key: String, fallback: String): String {
    val language = context.getSharedPreferences("fc27_preferences", Context.MODE_PRIVATE)
      .getString("app_language", "en") ?: "en"
    return translations[language]?.get(key) ?: fallback
  }
}
