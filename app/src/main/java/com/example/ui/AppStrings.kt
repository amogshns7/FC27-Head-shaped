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
      "trophies" to "جام‌ها", "language" to "زبان",
      "audio_atmosphere" to "صدا و فضای ورزشگاه", "sound_effects" to "افکت‌های صوتی (ضربه و سوت)",
      "stadium_crowd" to "تماشاگران و تشویق گل", "haptic_feedback" to "بازخورد لرزشی",
      "master_sfx" to "میزان صدای اصلی", "gameplay_controls" to "بازی و کنترل‌ها",
      "default_difficulty" to "درجه سختی پیش‌فرض", "default_match_format" to "قالب پیش‌فرض مسابقه",
      "default_weather" to "آب‌وهوای پیش‌فرض", "reset_all" to "پاک کردن همه پیشرفت‌های ذخیره‌شده",
      "store" to "فروشگاه کوین", "store_subtitle" to "لباس‌ها و خرید آنلاین", "store_title" to "فروشگاه رسمی بازی", "store_online" to "برای خرید باید آنلاین باشی", "store_balance" to "موجودی فعلی", "store_welcome" to "هدیه شروع: ۵۰ کوین پس از تأیید حساب", "store_stage" to "جایزه مرحله: ۱۰۰ کوین پس از ثبت نتیجه", "store_kit" to "ست لباس ویژه", "store_coming" to "قیمت و خرید پس از اتصال بازار فعال می‌شود", "store_security" to "پرداخت و موجودی باید توسط سرور تأیید شوند."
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
      "trophies" to "TROPHIES", "language" to "LANGUAGE",
      "audio_atmosphere" to "AUDIO & ATMOSPHERE", "sound_effects" to "Sound Effects (Kicks & Whistle)",
      "stadium_crowd" to "Stadium Crowd & Goal Roar", "haptic_feedback" to "Haptic Vibration Feedback",
      "master_sfx" to "Master SFX Volume", "gameplay_controls" to "GAMEPLAY & CONTROLS",
      "default_difficulty" to "Default Difficulty", "default_match_format" to "Default Match Format",
      "default_weather" to "Default Weather", "reset_all" to "RESET ALL SAVED PROGRESS",
      "store" to "COIN STORE", "store_subtitle" to "Kits, items & online purchases", "store_title" to "Official Game Store", "store_online" to "Go online to make purchases", "store_balance" to "Current balance", "store_welcome" to "Welcome reward: 50 coins after account verification", "store_stage" to "Stage reward: 100 coins after result verification", "store_kit" to "Special kit set", "store_coming" to "Pricing and checkout will activate with Bazaar integration", "store_security" to "Payments and coin balances must be verified by the server."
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
      "trophies" to "TROFEOS", "language" to "IDIOMA",
      "audio_atmosphere" to "AUDIO Y AMBIENTE", "sound_effects" to "Efectos de sonido (golpes y silbato)",
      "stadium_crowd" to "Público y celebración de goles", "haptic_feedback" to "Respuesta por vibración",
      "master_sfx" to "Volumen general de efectos", "gameplay_controls" to "JUEGO Y CONTROLES",
      "default_difficulty" to "Dificultad predeterminada", "default_match_format" to "Formato de partido predeterminado",
      "default_weather" to "Clima predeterminado", "reset_all" to "RESTABLECER TODO EL PROGRESO GUARDADO",
      "store" to "TIENDA DE MONEDAS", "store_subtitle" to "Equipaciones, artículos y compras online", "store_title" to "Tienda oficial del juego", "store_online" to "Conéctate para realizar compras", "store_balance" to "Saldo actual", "store_welcome" to "Regalo inicial: 50 monedas tras verificar la cuenta", "store_stage" to "Recompensa de fase: 100 monedas tras verificar el resultado", "store_kit" to "Conjunto especial", "store_coming" to "El precio y el pago se activarán al integrar Bazaar", "store_security" to "El servidor debe verificar los pagos y el saldo."
    ),
    "pt-BR" to mapOf(
      "kick_off" to "COMEÇAR", "quick_match" to "Jogo rápido • 1 contra 1 / 2 contra 2",
      "career" to "MODO CARREIRA", "continue_season" to "Continuar temporada", "manage_club" to "Gerir clube",
      "tournament" to "TORNEIO", "global_competitions" to "8 competições globais",
      "champions_league" to "LIGA DOS CAMPEÕES", "elite_cup" to "Taça de elite da Europa",
      "league_mode" to "MODO LIGA", "full_season" to "Classificação da época completa",
      "world_cup" to "CAMPEONATO DO MUNDO", "national_teams" to "16 seleções nacionais",
      "training" to "MODO DE TREINO", "training_subtitle" to "Exercícios, alvos e penáltis",
      "custom_match" to "JOGO PERSONALIZADO", "physics_lab" to "Laboratório de física e regras",
      "settings" to "DEFINIÇÕES", "audio_controls_saves" to "Áudio, controlos e gravações",
      "trophies" to "TROFÉUS", "language" to "IDIOMA",
      "audio_atmosphere" to "ÁUDIO E AMBIENTE", "sound_effects" to "Efeitos sonoros (chutes e apito)",
      "stadium_crowd" to "Público do estádio e festejo de golos", "haptic_feedback" to "Resposta por vibração",
      "master_sfx" to "Volume geral dos efeitos", "gameplay_controls" to "JOGO E CONTROLOS",
      "default_difficulty" to "Dificuldade predefinida", "default_match_format" to "Formato de jogo predefinido",
      "default_weather" to "Clima predefinido", "reset_all" to "REPOR TODO O PROGRESSO GUARDADO",
      "store" to "LOJA DE MOEDAS", "store_subtitle" to "Equipamentos, itens e compras online", "store_title" to "Loja oficial do jogo", "store_online" to "Fique online para fazer compras", "store_balance" to "Saldo atual", "store_welcome" to "Presente inicial: 50 moedas após verificar a conta", "store_stage" to "Recompensa de fase: 100 moedas após verificar o resultado", "store_kit" to "Conjunto especial", "store_coming" to "Preço e pagamento serão ativados com a integração do Bazaar", "store_security" to "O servidor deve verificar os pagamentos e o saldo."
    )
  )

  fun text(context: Context, key: String, fallback: String): String {
    val language = context.getSharedPreferences("fc27_preferences", Context.MODE_PRIVATE)
      .getString("app_language", "en") ?: "en"
    return translations[language]?.get(key) ?: fallback
  }
}
