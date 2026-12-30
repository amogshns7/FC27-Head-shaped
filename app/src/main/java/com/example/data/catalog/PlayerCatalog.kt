package com.example.data.catalog

import com.example.data.model.FacialHair
import com.example.data.model.HairStyle
import com.example.data.model.Player
import com.example.data.model.PlayerAppearance
import com.example.data.model.Position
import com.example.data.model.SpecialAbility

object PlayerCatalog {
  private fun p(
    id: String,
    name: String,
    short: String,
    nat: String,
    flag: String,
    pos: Position,
    num: Int,
    ovr: Int,
    spd: Int,
    sho: Int,
    pas: Int,
    dri: Int,
    def: Int,
    phy: Int,
    valM: Int,
    clubId: String,
    natId: String,
    ability: SpecialAbility,
    skin: Long,
    hair: HairStyle,
    hairColor: Long,
    beard: FacialHair = FacialHair.NONE,
    boot: Long = 0xFFB8FF2C,
    thickBrow: Boolean = false,
    headScale: Float = 1.0f,
  ) =
    Player(
      id = id,
      name = name,
      shortName = short,
      nationality = nat,
      flag = flag,
      position = pos,
      number = num,
      ovr = ovr,
      speed = spd,
      shooting = sho,
      passing = pas,
      dribbling = dri,
      defense = def,
      physical = phy,
      valueM = valM,
      wageK = (valM * 2.2f).toInt().coerceAtLeast(35),
      contractYears = (2..5).random(kotlin.random.Random(id.hashCode())),
      clubId = clubId,
      nationalTeamId = natId,
      specialAbility = ability,
      appearance =
        PlayerAppearance(
          skinToneHex = skin,
          hairStyle = hair,
          hairColorHex = hairColor,
          facialHair = beard,
          bootColorHex = boot,
          eyebrowThick = thickBrow,
          headScale = headScale,
        ),
    )

  val allPlayers: List<Player> =
    listOf(
      // --- GLOBAL SUPERSTARS & REAL MADRID ---
      p("mbappe", "Kylian Mbappé", "MBAPPÉ", "France", "FR", Position.FWD, 9, 93, 97, 91, 82, 93, 38, 79, 180, "real_madrid", "france", SpecialAbility.LIGHTNING_DASH, 0xFFB07850, HairStyle.BUZZ, 0xFF1A1412, FacialHair.NONE, 0xFF00D2FF, true, 1.02f),
      p("vinicius", "Vinícius Júnior", "VINÍCIUS", "Brazil", "BR", Position.FWD, 7, 92, 96, 86, 83, 95, 32, 72, 175, "real_madrid", "brazil", SpecialAbility.CURVE_WIZARD, 0xFF7A4B2C, HairStyle.FADE, 0xFF141110, FacialHair.STUBBLE, 0xFFFFB800, true, 1.0f),
      p("bellingham", "Jude Bellingham", "BELLINGHAM", "England", "EN", Position.MID, 5, 91, 84, 86, 87, 90, 79, 86, 170, "real_madrid", "england", SpecialAbility.POWER_ROCKET, 0xFFC58C60, HairStyle.BUZZ, 0xFF1C1612, FacialHair.STUBBLE, 0xFFFFFFFF, true, 1.04f),
      p("courtois", "Thibaut Courtois", "COURTOIS", "Belgium", "BE", Position.GK, 1, 90, 58, 42, 78, 52, 88, 86, 55, "real_madrid", "belgium", SpecialAbility.IRON_WALL, 0xFFEBC3A2, HairStyle.SHORT, 0xFF4A3628, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),

      // --- BARCELONA ---
      p("yamal", "Lamine Yamal", "YAMAL", "Spain", "ES", Position.FWD, 19, 89, 92, 83, 86, 94, 30, 62, 165, "barcelona", "spain", SpecialAbility.CURVE_WIZARD, 0xFFBB855B, HairStyle.CURLY, 0xFF1A1614, FacialHair.NONE, 0xFFFF3358, true, 1.05f),
      p("lewandowski", "Robert Lewandowski", "LEWANDOWSKI", "Poland", "PL", Position.FWD, 9, 89, 77, 92, 80, 86, 44, 84, 48, "barcelona", "", SpecialAbility.POWER_ROCKET, 0xFFEEC8A8, HairStyle.SLICK, 0xFF3E2E22, FacialHair.STUBBLE, 0xFFFFB800, true, 1.02f),
      p("pedri", "Pedri González", "PEDRI", "Spain", "ES", Position.MID, 8, 88, 82, 76, 89, 91, 68, 69, 110, "barcelona", "spain", SpecialAbility.MAGNET_TRAP, 0xFFE5BA96, HairStyle.SHORT, 0xFF281F19, FacialHair.NONE, 0xFFB8FF2C, true, 1.0f),
      p("ter_stegen", "Marc ter Stegen", "TER STEGEN", "Germany", "DE", Position.GK, 1, 88, 56, 40, 86, 55, 86, 80, 42, "barcelona", "germany", SpecialAbility.IRON_WALL, 0xFFF1CBB0, HairStyle.SLICK, 0xFF8C6B4A, FacialHair.STUBBLE, 0xFF00E676, false, 1.0f),

      // --- INTER MIAMI / LEGENDS (also available in Transfer Market & National Teams) ---
      p("messi", "Lionel Messi", "MESSI", "Argentina", "AR", Position.FWD, 10, 94, 86, 94, 95, 97, 36, 70, 95, "inter_miami", "argentina", SpecialAbility.CURVE_WIZARD, 0xFFE8BE9D, HairStyle.SHORT, 0xFF3A281E, FacialHair.BEARD, 0xFF00D2FF, true, 1.05f),
      p("ronaldo", "Cristiano Ronaldo", "RONALDO", "Portugal", "PT", Position.FWD, 7, 92, 87, 95, 82, 88, 38, 88, 85, "al_nassr", "portugal", SpecialAbility.SUPER_HEADER, 0xFFD9A67E, HairStyle.SLICK, 0xFF1F1612, FacialHair.NONE, 0xFFFFB800, true, 1.06f),
      p("mane", "Sadio Mané", "MANÉ", "Senegal", "SN", Position.FWD, 10, 87, 90, 86, 80, 88, 40, 78, 52, "al_nassr", "", SpecialAbility.LIGHTNING_DASH, 0xFF6C4229, HairStyle.SHORT, 0xFF171312, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),
      p("joao_felix", "João Félix", "FÉLIX", "Portugal", "PT", Position.FWD, 79, 86, 87, 84, 84, 90, 38, 68, 58, "al_nassr", "portugal", SpecialAbility.CURVE_WIZARD, 0xFFE5B996, HairStyle.SHORT, 0xFF281E18, FacialHair.NONE, 0xFFFFB800, false, 1.0f),
      p("samu_costa", "Samú Costa", "SAMÚ", "Portugal", "PT", Position.MID, 16, 83, 78, 72, 82, 79, 78, 82, 24, "al_nassr", "portugal", SpecialAbility.MAGNET_TRAP, 0xFFE2B592, HairStyle.SHORT, 0xFF2A2018, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),
      p("casemiro", "Casemiro", "CASEMIRO", "Brazil", "BR", Position.MID, 18, 86, 62, 72, 80, 76, 88, 90, 30, "inter_miami", "brazil", SpecialAbility.POWER_ROCKET, 0xFF9C6842, HairStyle.SHORT, 0xFF171312, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("german_berterame", "Germán Berterame", "BERTERAME", "Mexico", "MX", Position.FWD, 9, 83, 84, 84, 72, 82, 36, 78, 35, "inter_miami", "", SpecialAbility.POWER_ROCKET, 0xFFE2B592, HairStyle.SHORT, 0xFF2A2018, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("dayne_st_clair", "Dayne St. Clair", "ST. CLAIR", "Canada", "CA", Position.GK, 97, 84, 56, 34, 72, 50, 84, 82, 20, "inter_miami", "", SpecialAbility.IRON_WALL, 0xFFB9855F, HairStyle.SHORT, 0xFF2A2018, FacialHair.NONE, 0xFF00D2FF, false, 1.0f),
      p("neymar", "Neymar Jr", "NEYMAR", "Brazil", "BR", Position.FWD, 10, 89, 87, 86, 88, 95, 34, 65, 68, "psg", "brazil", SpecialAbility.TORNADO_VOLLEY, 0xFFC79066, HairStyle.SPIKY, 0xFF33261E, FacialHair.GOATEE, 0xFFFF3358, false, 1.02f),

      // --- MANCHESTER CITY ---
      p("haaland", "Erling Haaland", "HAALAND", "Norway", "NO", Position.FWD, 9, 93, 91, 95, 72, 82, 46, 94, 185, "man_city", "norway", SpecialAbility.POWER_ROCKET, 0xFFF2CCB0, HairStyle.BLONDE_LONG, 0xFFE2BE6A, FacialHair.NONE, 0xFFB8FF2C, true, 1.08f),
      p("de_bruyne", "Kevin De Bruyne", "DE BRUYNE", "Belgium", "BE", Position.MID, 17, 91, 79, 88, 96, 88, 66, 78, 90, "man_city", "belgium", SpecialAbility.CURVE_WIZARD, 0xFFF4D1B8, HairStyle.SHORT, 0xFFC99B58, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("foden", "Phil Foden", "FODEN", "England", "EN", Position.MID, 47, 89, 87, 85, 88, 92, 54, 66, 125, "man_city", "england", SpecialAbility.MAGNET_TRAP, 0xFFEFCCB2, HairStyle.FADE, 0xFF5A4636, FacialHair.NONE, 0xFF00E5FF, false, 1.0f),
      p("ederson", "Ederson Moraes", "EDERSON", "Brazil", "BR", Position.GK, 31, 88, 62, 52, 91, 60, 86, 84, 48, "man_city", "brazil", SpecialAbility.IRON_WALL, 0xFFCD9A70, HairStyle.BUZZ, 0xFF231C18, FacialHair.BEARD, 0xFF00D2FF, false, 1.0f),

      // --- LIVERPOOL ---
      p("salah", "Mohamed Salah", "SALAH", "Egypt", "EG", Position.FWD, 11, 91, 92, 90, 84, 92, 46, 78, 120, "liverpool", "egypt", SpecialAbility.CURVE_WIZARD, 0xFFC58D62, HairStyle.CURLY, 0xFF1A1412, FacialHair.BEARD, 0xFFFF3358, true, 1.03f),
      p("van_dijk", "Virgil van Dijk", "VAN DIJK", "Netherlands", "NL", Position.DEF, 4, 90, 79, 64, 78, 72, 93, 91, 72, "liverpool", "netherlands", SpecialAbility.SUPER_HEADER, 0xFFAC7650, HairStyle.PONYTAIL, 0xFF1C1612, FacialHair.BEARD, 0xFFFFB800, true, 1.04f),
      p("mac_allister", "Alexis Mac Allister", "MAC ALLISTER", "Argentina", "AR", Position.MID, 10, 87, 77, 81, 88, 86, 76, 78, 85, "liverpool", "argentina", SpecialAbility.TORNADO_VOLLEY, 0xFFEBC3A2, HairStyle.SHORT, 0xFF6B3F24, FacialHair.BEARD, 0xFFB8FF2C, false, 1.0f),
      p("alisson", "Alisson Becker", "ALISSON", "Brazil", "BR", Position.GK, 1, 89, 55, 42, 83, 52, 89, 85, 50, "liverpool", "brazil", SpecialAbility.IRON_WALL, 0xFFE4B794, HairStyle.SHORT, 0xFF3E2B1E, FacialHair.BEARD, 0xFFFF3358, false, 1.0f),

      // --- ARSENAL ---
      p("saka", "Bukayo Saka", "SAKA", "England", "EN", Position.FWD, 7, 89, 89, 85, 86, 90, 62, 74, 140, "arsenal", "england", SpecialAbility.CURVE_WIZARD, 0xFF6F4329, HairStyle.FADE, 0xFF151210, FacialHair.NONE, 0xFFFF3358, false, 1.0f),
      p("odegaard", "Martin Ødegaard", "ØDEGAARD", "Norway", "NO", Position.MID, 8, 89, 81, 82, 92, 90, 64, 71, 118, "arsenal", "norway", SpecialAbility.MAGNET_TRAP, 0xFFF3CEB3, HairStyle.SLICK, 0xFFD2B26B, FacialHair.STUBBLE, 0xFFB8FF2C, false, 1.0f),
      p("rice", "Declan Rice", "RICE", "England", "EN", Position.MID, 41, 88, 80, 74, 85, 83, 86, 87, 115, "arsenal", "england", SpecialAbility.POWER_ROCKET, 0xFFEAC4A4, HairStyle.SHORT, 0xFF4F3828, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("raya", "David Raya", "RAYA", "Spain", "ES", Position.GK, 22, 85, 57, 38, 80, 54, 85, 78, 36, "arsenal", "spain", SpecialAbility.IRON_WALL, 0xFFE3B796, HairStyle.SHORT, 0xFF281D16, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),

      // --- MANCHESTER UNITED ---
      p("bruno", "Bruno Fernandes", "BRUNO", "Portugal", "PT", Position.MID, 8, 88, 79, 85, 91, 86, 68, 75, 82, "man_utd", "portugal", SpecialAbility.CURVE_WIZARD, 0xFFE3B594, HairStyle.SHORT, 0xFF2D211A, FacialHair.BEARD, 0xFFFF3358, false, 1.0f),
      p("rashford", "Marcus Rashford", "RASHFORD", "England", "EN", Position.FWD, 10, 85, 92, 85, 79, 86, 42, 76, 70, "man_utd", "england", SpecialAbility.LIGHTNING_DASH, 0xFF7B4E30, HairStyle.FADE, 0xFF141110, FacialHair.STUBBLE, 0xFFB8FF2C, false, 1.0f),
      p("onana", "André Onana", "ONANA", "Cameroon", "CM", Position.GK, 24, 84, 59, 40, 82, 56, 84, 82, 34, "man_utd", "", SpecialAbility.IRON_WALL, 0xFF6A4028, HairStyle.BUZZ, 0xFF121010, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),

      // --- CHELSEA ---
      p("palmer", "Cole Palmer", "PALMER", "England", "EN", Position.MID, 20, 88, 84, 86, 88, 89, 52, 69, 122, "chelsea", "england", SpecialAbility.ICE_FREEZE, 0xFFF2CCB1, HairStyle.FADE, 0xFF6F563F, FacialHair.NONE, 0xFF00E5FF, false, 1.02f),
      p("jackson", "Nicolas Jackson", "JACKSON", "Senegal", "SN", Position.FWD, 15, 83, 89, 80, 72, 82, 42, 80, 56, "chelsea", "", SpecialAbility.LIGHTNING_DASH, 0xFF5F3822, HairStyle.BRAIDS, 0xFF151110, FacialHair.NONE, 0xFFB8FF2C, false, 1.0f),
      p("enzo", "Enzo Fernández", "ENZO", "Argentina", "AR", Position.MID, 8, 85, 76, 79, 87, 84, 74, 76, 78, "chelsea", "argentina", SpecialAbility.MAGNET_TRAP, 0xFFE5BA96, HairStyle.FADE, 0xFF281F19, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("sanchez", "Robert Sánchez", "SÁNCHEZ", "Spain", "ES", Position.GK, 1, 82, 54, 36, 72, 48, 83, 82, 26, "chelsea", "spain", SpecialAbility.IRON_WALL, 0xFFE0B490, HairStyle.SHORT, 0xFF2A2018, FacialHair.STUBBLE, 0xFF00E676, false, 1.0f),

      // --- BAYERN MUNICH ---
      p("kane", "Harry Kane", "KANE", "England", "EN", Position.FWD, 9, 91, 76, 95, 86, 83, 48, 86, 115, "bayern", "england", SpecialAbility.POWER_ROCKET, 0xFFF2CBB0, HairStyle.SLICK, 0xFF7B5B3E, FacialHair.STUBBLE, 0xFFFFB800, false, 1.03f),
      p("musiala", "Jamal Musiala", "MUSIALA", "Germany", "DE", Position.MID, 42, 89, 89, 83, 85, 94, 58, 66, 145, "bayern", "germany", SpecialAbility.TORNADO_VOLLEY, 0xFFC58C60, HairStyle.CURLY, 0xFF1C1612, FacialHair.NONE, 0xFFFF3358, false, 1.02f),
      p("kimmich", "Joshua Kimmich", "KIMMICH", "Germany", "DE", Position.MID, 6, 87, 74, 75, 90, 84, 83, 79, 68, "bayern", "germany", SpecialAbility.MAGNET_TRAP, 0xFFEEC8A8, HairStyle.SHORT, 0xFF6B4F36, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("neuer", "Manuel Neuer", "NEUER", "Germany", "DE", Position.GK, 1, 87, 56, 40, 84, 55, 87, 84, 24, "bayern", "germany", SpecialAbility.IRON_WALL, 0xFFF1CBB0, HairStyle.SHORT, 0xFF8A6B4A, FacialHair.NONE, 0xFFFFB800, false, 1.0f),

      // --- BORUSSIA DORTMUND ---
      p("guirassy", "Serhou Guirassy", "GUIRASSY", "Guinea", "GN", Position.FWD, 9, 85, 82, 87, 74, 80, 42, 86, 52, "dortmund", "", SpecialAbility.SUPER_HEADER, 0xFF6C4229, HairStyle.FADE, 0xFF141110, FacialHair.BEARD, 0xFFFFB800, false, 1.0f),
      p("adeyemi", "Karim Adeyemi", "ADEYEMI", "Germany", "DE", Position.FWD, 27, 83, 96, 78, 74, 85, 38, 72, 48, "dortmund", "germany", SpecialAbility.LIGHTNING_DASH, 0xFF8B5836, HairStyle.AFRO, 0xFF161312, FacialHair.NONE, 0xFFB8FF2C, false, 1.0f),
      p("brandt", "Julian Brandt", "BRANDT", "Germany", "DE", Position.MID, 10, 85, 79, 80, 88, 86, 58, 72, 54, "dortmund", "germany", SpecialAbility.CURVE_WIZARD, 0xFFF3CFB5, HairStyle.SHORT, 0xFFD4B56C, FacialHair.NONE, 0xFFFFB800, false, 1.0f),
      p("kobel", "Gregor Kobel", "KOBEL", "Switzerland", "CH", Position.GK, 1, 86, 54, 34, 72, 48, 86, 84, 42, "dortmund", "", SpecialAbility.IRON_WALL, 0xFFEFCCB2, HairStyle.SHORT, 0xFF523E2D, FacialHair.STUBBLE, 0xFFB8FF2C, false, 1.0f),

      // --- PARIS SG ---
      p("dembele", "Ousmane Dembélé", "DEMBÉLÉ", "France", "FR", Position.FWD, 10, 88, 95, 81, 84, 92, 36, 66, 92, "psg", "france", SpecialAbility.LIGHTNING_DASH, 0xFF6B4026, HairStyle.FADE, 0xFF141110, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("hakimi", "Achraf Hakimi", "HAKIMI", "Morocco", "MA", Position.DEF, 2, 87, 94, 76, 82, 84, 80, 78, 78, "psg", "morocco", SpecialAbility.LIGHTNING_DASH, 0xFFD19E76, HairStyle.FADE, 0xFF1C1612, FacialHair.BEARD, 0xFFFF3358, false, 1.0f),
      p("donnarumma", "Gianluigi Donnarumma", "DONNARUMMA", "Italy", "IT", Position.GK, 99, 89, 55, 36, 74, 52, 89, 88, 54, "psg", "italy", SpecialAbility.IRON_WALL, 0xFFEBC3A2, HairStyle.SHORT, 0xFF2B201A, FacialHair.STUBBLE, 0xFF00E5FF, false, 1.02f),

      // --- INTER MILAN ---
      p("lautaro", "Lautaro Martínez", "LAUTARO", "Argentina", "AR", Position.FWD, 10, 89, 86, 90, 78, 88, 48, 86, 110, "inter", "argentina", SpecialAbility.POWER_ROCKET, 0xFFE2B592, HairStyle.FADE, 0xFF1A1412, FacialHair.STUBBLE, 0xFF00D2FF, true, 1.02f),
      p("barella", "Nicolò Barella", "BARELLA", "Italy", "IT", Position.MID, 23, 87, 83, 78, 88, 88, 80, 78, 86, "inter", "italy", SpecialAbility.TORNADO_VOLLEY, 0xFFEAC2A0, HairStyle.SHORT, 0xFF423022, FacialHair.STUBBLE, 0xFFB8FF2C, false, 1.0f),
      p("thuram", "Marcus Thuram", "THURAM", "France", "FR", Position.FWD, 9, 86, 90, 84, 76, 85, 44, 86, 76, "inter", "france", SpecialAbility.SUPER_HEADER, 0xFF6E442A, HairStyle.BUZZ, 0xFF151210, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),
      p("sommer", "Yann Sommer", "SOMMER", "Switzerland", "CH", Position.GK, 1, 86, 54, 34, 76, 50, 86, 78, 22, "inter", "", SpecialAbility.IRON_WALL, 0xFFF0CAB0, HairStyle.SLICK, 0xFF3E2D22, FacialHair.BEARD, 0xFF00E676, false, 1.0f),

      // --- AC MILAN ---
      p("leao", "Rafael Leão", "LEÃO", "Portugal", "PT", Position.FWD, 10, 88, 95, 82, 80, 91, 34, 80, 96, "ac_milan", "portugal", SpecialAbility.LIGHTNING_DASH, 0xFF71452C, HairStyle.BRAIDS, 0xFF141110, FacialHair.NONE, 0xFFFF3358, false, 1.03f),
      p("pulisic", "Christian Pulisic", "PULISIC", "USA", "US", Position.FWD, 11, 85, 88, 82, 82, 88, 42, 68, 58, "ac_milan", "usa", SpecialAbility.CURVE_WIZARD, 0xFFEEC7A8, HairStyle.SHORT, 0xFF4C3828, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("theo", "Theo Hernández", "HERNÁNDEZ", "France", "FR", Position.DEF, 19, 87, 95, 76, 80, 84, 81, 84, 72, "ac_milan", "france", SpecialAbility.POWER_ROCKET, 0xFFE8BEA0, HairStyle.FADE, 0xFFE0C878, FacialHair.NONE, 0xFFFF3358, false, 1.0f),
      p("maignan", "Mike Maignan", "MAIGNAN", "France", "FR", Position.GK, 16, 87, 56, 38, 82, 54, 87, 84, 44, "ac_milan", "france", SpecialAbility.IRON_WALL, 0xFF6B4026, HairStyle.BUZZ, 0xFF121010, FacialHair.STUBBLE, 0xFFFF3358, false, 1.0f),

      // --- JUVENTUS ---
      p("vlahovic", "Dušan Vlahović", "VLAHOVIĆ", "Serbia", "RS", Position.FWD, 9, 85, 82, 88, 74, 80, 42, 86, 68, "juventus", "", SpecialAbility.POWER_ROCKET, 0xFFEFCCB0, HairStyle.SHORT, 0xFF281F19, FacialHair.STUBBLE, 0xFFFFFFFF, true, 1.0f),
      p("yildiz", "Kenan Yıldız", "YILDIZ", "Turkey", "TR", Position.FWD, 10, 83, 86, 80, 80, 88, 36, 70, 58, "juventus", "", SpecialAbility.TORNADO_VOLLEY, 0xFFEAC2A2, HairStyle.MESSY, 0xFF2A2018, FacialHair.NONE, 0xFFB8FF2C, false, 1.0f),
      p("bremer", "Gleison Bremer", "BREMER", "Brazil", "BR", Position.DEF, 3, 86, 81, 56, 68, 66, 88, 88, 60, "juventus", "brazil", SpecialAbility.SUPER_HEADER, 0xFF9C6842, HairStyle.BUZZ, 0xFF171312, FacialHair.STUBBLE, 0xFFFFFFFF, false, 1.0f),
      p("di_gregorio", "Michele Di Gregorio", "DI GREGORIO", "Italy", "IT", Position.GK, 29, 83, 52, 34, 72, 48, 83, 80, 26, "juventus", "italy", SpecialAbility.IRON_WALL, 0xFFE7BD9C, HairStyle.SHORT, 0xFF2C211A, FacialHair.BEARD, 0xFF00D2FF, false, 1.0f),

      // --- ATLETICO MADRID ---
      p("griezmann", "Antoine Griezmann", "GRIEZMANN", "France", "FR", Position.FWD, 7, 88, 82, 88, 88, 89, 58, 72, 48, "atletico", "france", SpecialAbility.CURVE_WIZARD, 0xFFF1CBB0, HairStyle.HEADBAND, 0xFFD9B675, FacialHair.STUBBLE, 0xFFFF3358, false, 1.02f),
      p("alvarez", "Julián Álvarez", "ÁLVAREZ", "Argentina", "AR", Position.FWD, 19, 87, 88, 86, 82, 87, 56, 78, 92, "atletico", "argentina", SpecialAbility.POWER_ROCKET, 0xFFE8BE9D, HairStyle.SHORT, 0xFF2E221A, FacialHair.NONE, 0xFF00D2FF, false, 1.0f),
      p("de_paul", "Rodrigo De Paul", "DE PAUL", "Argentina", "AR", Position.MID, 5, 84, 78, 76, 84, 84, 78, 82, 44, "atletico", "argentina", SpecialAbility.TORNADO_VOLLEY, 0xFFE4B896, HairStyle.HEADBAND, 0xFF3E2D22, FacialHair.BEARD, 0xFFB8FF2C, false, 1.0f),
      p("oblak", "Jan Oblak", "OBLAK", "Slovenia", "SI", Position.GK, 13, 89, 52, 34, 72, 48, 90, 86, 46, "atletico", "", SpecialAbility.IRON_WALL, 0xFFF0C9AE, HairStyle.BUZZ, 0xFF3E2E22, FacialHair.BEARD, 0xFFFF3358, false, 1.0f),

      // --- ADDITIONAL NATIONAL STARS (Croatia, Japan, Morocco, USA, Netherlands, Argentina GK) ---
      p("emiliano", "Emiliano Martínez", "MARTÍNEZ", "Argentina", "AR", Position.GK, 23, 88, 54, 40, 78, 52, 88, 86, 45, "arsenal", "argentina", SpecialAbility.IRON_WALL, 0xFFE2B490, HairStyle.FADE, 0xFF2B201A, FacialHair.STUBBLE, 0xFF00D2FF, true, 1.02f),
      p("modric", "Luka Modrić", "MODRIĆ", "Croatia", "HR", Position.MID, 10, 88, 74, 78, 94, 90, 72, 68, 28, "real_madrid", "croatia", SpecialAbility.CURVE_WIZARD, 0xFFF2CBB0, HairStyle.HEADBAND, 0xFFC59B5E, FacialHair.STUBBLE, 0xFFFF3358, false, 1.02f),
      p("kubo", "Takefusa Kubo", "KUBO", "Japan", "JP", Position.FWD, 14, 85, 90, 81, 84, 91, 42, 64, 62, "real_madrid", "japan", SpecialAbility.TORNADO_VOLLEY, 0xFFF0C9A4, HairStyle.MESSY, 0xFF1A1614, FacialHair.NONE, 0xFF00D2FF, false, 1.02f),
      p("mitoma", "Kaoru Mitoma", "MITOMA", "Japan", "JP", Position.FWD, 7, 84, 91, 79, 78, 89, 44, 68, 48, "arsenal", "japan", SpecialAbility.LIGHTNING_DASH, 0xFFF2CBA8, HairStyle.SHORT, 0xFF1C1714, FacialHair.NONE, 0xFFB8FF2C, false, 1.0f),
      p("marmoush", "Omar Marmoush", "MARMOUSH", "Egypt", "EG", Position.FWD, 7, 85, 92, 84, 78, 86, 36, 74, 66, "man_city", "egypt", SpecialAbility.POWER_ROCKET, 0xFFD9A67E, HairStyle.SHORT, 0xFF1A1412, FacialHair.STUBBLE, 0xFFFFB800, false, 1.0f),
      p("gakpo", "Cody Gakpo", "GAKPO", "Netherlands", "NL", Position.FWD, 11, 85, 87, 84, 80, 85, 44, 80, 62, "liverpool", "netherlands", SpecialAbility.CURVE_WIZARD, 0xFF9C6944, HairStyle.FADE, 0xFF141110, FacialHair.STUBBLE, 0xFFFF7A00, false, 1.0f),
      p("rodri", "Rodri Hernández", "RODRI", "Spain", "ES", Position.MID, 16, 91, 72, 82, 92, 84, 88, 88, 130, "man_city", "spain", SpecialAbility.POWER_ROCKET, 0xFFECBF9E, HairStyle.SHORT, 0xFF3E2D20, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("lukaku", "Romelu Lukaku", "LUKAKU", "Belgium", "BE", Position.FWD, 9, 85, 82, 86, 72, 76, 38, 95, 42, "inter", "belgium", SpecialAbility.POWER_ROCKET, 0xFF5D3722, HairStyle.BALD, 0xFF121010, FacialHair.BEARD, 0xFFFF3358, true, 1.06f),
      p("en_nesyri", "Youssef En-Nesyri", "EN-NESYRI", "Morocco", "MA", Position.FWD, 19, 83, 84, 83, 68, 76, 40, 88, 36, "atletico", "morocco", SpecialAbility.SUPER_HEADER, 0xFFC7926A, HairStyle.FADE, 0xFF1B1512, FacialHair.STUBBLE, 0xFFFF3358, false, 1.0f),
      p("bono", "Yassine Bounou", "BONO", "Morocco", "MA", Position.GK, 1, 86, 54, 34, 72, 50, 86, 82, 24, "atletico", "morocco", SpecialAbility.IRON_WALL, 0xFFD9A682, HairStyle.SHORT, 0xFF281F1A, FacialHair.BEARD, 0xFF00E676, false, 1.0f),
      p("gvardiol", "Joško Gvardiol", "GVARDIOL", "Croatia", "HR", Position.DEF, 24, 86, 82, 68, 78, 78, 88, 86, 82, "man_city", "croatia", SpecialAbility.IRON_WALL, 0xFFECBF9E, HairStyle.SHORT, 0xFF3E2D20, FacialHair.BEARD, 0xFF00D2FF, false, 1.0f),
      p("livakovic", "Dominik Livaković", "LIVAKOVIĆ", "Croatia", "HR", Position.GK, 1, 84, 52, 32, 70, 48, 84, 80, 18, "juventus", "croatia", SpecialAbility.IRON_WALL, 0xFFEFCCB0, HairStyle.SHORT, 0xFF35261C, FacialHair.STUBBLE, 0xFFFF3358, false, 1.0f),
      p("reyna", "Giovanni Reyna", "REYNA", "USA", "US", Position.MID, 7, 81, 82, 78, 82, 85, 42, 68, 32, "dortmund", "usa", SpecialAbility.MAGNET_TRAP, 0xFFEBC3A2, HairStyle.SHORT, 0xFF423022, FacialHair.NONE, 0xFF00D2FF, false, 1.0f),
      p("turner", "Matt Turner", "TURNER", "USA", "US", Position.GK, 1, 80, 52, 32, 68, 46, 81, 78, 12, "chelsea", "usa", SpecialAbility.IRON_WALL, 0xFFF1CBB0, HairStyle.SHORT, 0xFF5A402A, FacialHair.STUBBLE, 0xFFFF3358, false, 1.0f),
      p("diogo_costa", "Diogo Costa", "DIOGO COSTA", "Portugal", "PT", Position.GK, 22, 86, 56, 36, 78, 52, 86, 82, 46, "man_utd", "portugal", SpecialAbility.IRON_WALL, 0xFFE5B996, HairStyle.SHORT, 0xFF281E18, FacialHair.STUBBLE, 0xFF00E676, false, 1.0f),
      p("suzuki", "Zion Suzuki", "SUZUKI", "Japan", "JP", Position.GK, 23, 81, 58, 34, 72, 48, 81, 82, 18, "inter", "japan", SpecialAbility.IRON_WALL, 0xFFC58C60, HairStyle.FADE, 0xFF151210, FacialHair.NONE, 0xFF00D2FF, false, 1.0f),
      p("el_shenawy", "Mohamed El Shenawy", "EL SHENAWY", "Egypt", "EG", Position.GK, 1, 82, 52, 32, 68, 46, 82, 84, 10, "liverpool", "egypt", SpecialAbility.IRON_WALL, 0xFFC9966E, HairStyle.SHORT, 0xFF1A1412, FacialHair.BEARD, 0xFFFF3358, false, 1.0f),
      p("nyland", "Ørjan Nyland", "NYLAND", "Norway", "NO", Position.GK, 12, 80, 52, 30, 68, 44, 80, 80, 8, "dortmund", "norway", SpecialAbility.IRON_WALL, 0xFFF3CFB5, HairStyle.SHORT, 0xFFC5A25D, FacialHair.STUBBLE, 0xFF00D2FF, false, 1.0f),
      p("verbbruggen", "Bart Verbruggen", "VERBRUGGEN", "Netherlands", "NL", Position.GK, 1, 83, 56, 34, 76, 50, 83, 82, 26, "arsenal", "netherlands", SpecialAbility.IRON_WALL, 0xFFF4D1B8, HairStyle.SHORT, 0xFF9C7B4C, FacialHair.NONE, 0xFFFF7A00, false, 1.0f),
    )

  private val byId = allPlayers.associateBy { it.id }

  fun getById(id: String): Player = byId[id] ?: allPlayers.first()

  fun getOrNull(id: String?): Player? = id?.let { byId[it] }

  fun playersForIds(ids: List<String>): List<Player> = ids.mapNotNull { byId[it] }
}
