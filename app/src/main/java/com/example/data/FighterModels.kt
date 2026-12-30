package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ProjectileKind {
    ESPETO,
    CHINELO,
    BOLETO,
    WHEY,
    PIX,
    VINIL,
    PIZZA,
    CARIMBO
}

enum class BodyArchetype(
    val id: String,
    val label: String,
    val shirtColor: Color,
    val pantsColor: Color,
    val accentColor: Color,
    val gloveColor: Color,
    val power: Int,
    val speed: Int,
    val zoeira: Int,
    val projectileKind: ProjectileKind,
    val defaultSpecialName: String,
    val defaultTaunts: List<String>
) {
    CHURRASQUEIRO(
        id = "churrasqueiro",
        label = "Churrasqueiro",
        shirtColor = Color(0xFFFFFFFF),
        pantsColor = Color(0xFF283593),
        accentColor = Color(0xFFFF3B30),
        gloveColor = Color(0xFFFF5252),
        power = 9,
        speed = 5,
        zoeira = 7,
        projectileKind = ProjectileKind.ESPETO,
        defaultSpecialName = "PICANHA METEÓRICA",
        defaultTaunts = listOf("Passa o pão de alho!", "Carvão tá no ponto!", "Vai no bem passado!")
    ),
    TIA_DO_ZAP(
        id = "tia_do_zap",
        label = "Tia do Zap",
        shirtColor = Color(0xFFFF4FD8),
        pantsColor = Color(0xFF6A1B9A),
        accentColor = Color(0xFFFFD23F),
        gloveColor = Color(0xFF00E5FF),
        power = 7,
        speed = 7,
        zoeira = 10,
        projectileKind = ProjectileKind.CHINELO,
        defaultSpecialName = "CHINELADA TELEGUIADA",
        defaultTaunts = listOf("Bom dia grupo!!", "Áudio de 8 minutos!", "Olha a chinela!")
    ),
    FARIA_LIMER(
        id = "faria_limer",
        label = "Faria Limer",
        shirtColor = Color(0xFF1E88E5),
        pantsColor = Color(0xFF263238),
        accentColor = Color(0xFFFFD23F),
        gloveColor = Color(0xFFFFD23F),
        power = 6,
        speed = 9,
        zoeira = 8,
        projectileKind = ProjectileKind.BOLETO,
        defaultSpecialName = "RAIO DO BOLETO",
        defaultTaunts = listOf("Faz o mindset!", "Paga meu café!", "Isso dá sinergia!")
    ),
    MAROMBA(
        id = "maromba",
        label = "Maromba",
        shirtColor = Color(0xFF34F58C),
        pantsColor = Color(0xFF1A1D2E),
        accentColor = Color(0xFFFF7A00),
        gloveColor = Color(0xFFFF7A00),
        power = 10,
        speed = 4,
        zoeira = 8,
        projectileKind = ProjectileKind.WHEY,
        defaultSpecialName = "WHEY EXPLODIDO",
        defaultTaunts = listOf("Tá pago, monstrão!", "Birl!!", "Frango de padaria!")
    ),
    NINJA_DO_PIX(
        id = "ninja_do_pix",
        label = "Ninja do Pix",
        shirtColor = Color(0xFF1B1F42),
        pantsColor = Color(0xFF0B0D1C),
        accentColor = Color(0xFF00E5FF),
        gloveColor = Color(0xFF34F58C),
        power = 7,
        speed = 10,
        zoeira = 9,
        projectileKind = ProjectileKind.PIX,
        defaultSpecialName = "PIX DE 1 REAL",
        defaultTaunts = listOf("Manda a chave!", "Caiu na conta!", "No crédito em 12x!")
    ),
    DJ(
        id = "dj",
        label = "DJ de Balada",
        shirtColor = Color(0xFF4A148C),
        pantsColor = Color(0xFF121226),
        accentColor = Color(0xFF00E5FF),
        gloveColor = Color(0xFFFF4FD8),
        power = 7,
        speed = 9,
        zoeira = 10,
        projectileKind = ProjectileKind.VINIL,
        defaultSpecialName = "SOLTA O GRAVE!",
        defaultTaunts = listOf("Taca-le grave!", "No beat da porrada!", "Sobe o som!")
    ),
    MOTOBOY(
        id = "motoboy",
        label = "Moto Boy",
        shirtColor = Color(0xFFFF3B30),
        pantsColor = Color(0xFF1F2A44),
        accentColor = Color(0xFFFFD23F),
        gloveColor = Color(0xFFFFD23F),
        power = 8,
        speed = 10,
        zoeira = 9,
        projectileKind = ProjectileKind.PIZZA,
        defaultSpecialName = "GRAU NA ENTREGA",
        defaultTaunts = listOf("Tô chegando, chefe!", "Corta pelo corredor!", "Pizza quente na cara!")
    ),
    VEREADOR(
        id = "vereador",
        label = "Vereador",
        shirtColor = Color(0xFF1A237E),
        pantsColor = Color(0xFF0D1333),
        accentColor = Color(0xFFFFD23F),
        gloveColor = Color(0xFFFFD23F),
        power = 9,
        speed = 6,
        zoeira = 10,
        projectileKind = ProjectileKind.CARIMBO,
        defaultSpecialName = "PROJETO DE LEI",
        defaultTaunts = listOf("Pela ordem, excelência!", "Voto vencido!", "Tá no orçamento!")
    );

    companion object {
        fun fromId(id: String): BodyArchetype = entries.firstOrNull { it.id == id } ?: CHURRASQUEIRO
    }
}

enum class MemeAccessory(val id: String, val label: String) {
    NONE("none", "Limpo"),
    THUG_GLASSES("thug", "Óculos Thug"),
    ANGRY_BROWS("brows", "Bravão"),
    SUPER_AURA("aura", "Aura Flame"),
    STRAW_HAT("hat", "Palhaço"),
    MUSTACHE("mustache", "Bigodão");

    companion object {
        fun fromId(id: String): MemeAccessory = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class StageId(
    val id: String,
    val label: String,
    val subtitle: String,
    @DrawableRes val bgRes: Int,
    val groundAccent: Color
) {
    CAMARA(
        id = "camara",
        label = "Câmara de Vereadores",
        subtitle = "Plenário oficial da lapada",
        bgRes = R.drawable.img_stage_camara,
        groundAccent = Color(0xFFFFD23F)
    ),
    PRACA_COBERTA(
        id = "praca_coberta",
        label = "Praça Coberta",
        subtitle = "Arena real com plateia e tobogã",
        bgRes = R.drawable.img_stage_praca,
        groundAccent = Color(0xFFFFD23F)
    ),
    BOTECO(
        id = "boteco",
        label = "Boteco da Esquina",
        subtitle = "Noite neon e tira-gosto",
        bgRes = R.drawable.img_stage_boteco,
        groundAccent = Color(0xFFFFD23F)
    ),
    FEIRA(
        id = "feira",
        label = "Praça da Feira",
        subtitle = "Sol forte e barraca de pastel",
        bgRes = R.drawable.img_stage_feira,
        groundAccent = Color(0xFF00E5FF)
    ),
    LAJE(
        id = "laje",
        label = "Laje do Pôr do Sol",
        subtitle = "Final épico com vista da cidade",
        bgRes = R.drawable.img_stage_laje,
        groundAccent = Color(0xFFFF7A00)
    )
}

enum class Difficulty(
    val label: String,
    val reactionDelay: Float,
    val aggression: Float,
    val blockChance: Float
) {
    TRANQUILO("Tranquilo", 0.58f, 0.35f, 0.14f),
    RAIZ("Raiz", 0.34f, 0.58f, 0.30f),
    CAOS("Modo Caos", 0.18f, 0.80f, 0.48f)
}

@Immutable
data class Fighter(
    val id: Long = 0L,
    val name: String,
    val victoryQuote: String,
    val specialName: String,
    val archetype: BodyArchetype,
    val accessory: MemeAccessory,
    val photoPath: String? = null,
    val defaultAvatarIndex: Int = 0,
    val headScale: Float = 1.15f,
    val headOffsetX: Float = 0f,
    val headOffsetY: Float = 0f,
    val bigHeadMode: Boolean = true,
    val isBuiltIn: Boolean = false
)

object MemePresets {
    val randomNames = listOf(
        "Mestre da Chinela",
        "Barão do Boleto",
        "Rei do Pão de Alho",
        "Capitão Gambiarra",
        "Tia do Bom Dia",
        "Zé do Pix",
        "Monstro do Whey",
        "Lord da Laje",
        "Doutor Preguiça",
        "Fera do Pastel",
        "Ninja do Wi-Fi",
        "Xamã do Café"
    )

    val randomQuotes = listOf(
        "Hoje eu acordei só pra distribuir lapada!",
        "Calma que o áudio de 8 minutos ainda vem!",
        "Ganhou? Então paga a coxinha!",
        "Nem precisei tirar a chinela do pé!",
        "Tá pago! Agora aceito um caldo de cana.",
        "Erro 404: dignidade do rival não encontrada!",
        "Respeita a história do boteco!",
        "Caiu no Pix da vitória, parceiro!"
    )

    val randomSpecials = listOf(
        "HADOUKEN DE PASTEL",
        "VOADORA DE CADEIRA",
        "CHINELADA SÔNICA",
        "RAIO DO BOLETO",
        "BOM DIA ATÔMICO",
        "PICANHA METEÓRICA",
        "PIX DE 1 REAL",
        "ÁUDIO INFINITO",
        "WHEY EXPLODIDO",
        "TAPÃO DE OURO"
    )

    val builtInFighters: List<FighterEntity> = listOf(
        FighterEntity(
            name = "JÓIA RARA",
            victoryQuote = "Aprovado por unanimidade na base da lapada!",
            specialName = "PROJETO APROVADO",
            archetypeId = BodyArchetype.FARIA_LIMER.id,
            accessoryId = MemeAccessory.NONE.id,
            photoPath = "res:img_fighter_tribuna",
            defaultAvatarIndex = 0,
            headScale = 1.04f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "Brabo dos Óculos",
            victoryQuote = "Nem tirei os óculos pra amassar você!",
            specialName = "OLHAR 4K ULTRA",
            archetypeId = BodyArchetype.NINJA_DO_PIX.id,
            accessoryId = MemeAccessory.NONE.id,
            photoPath = "res:img_fighter_oculos",
            defaultAvatarIndex = 2,
            headScale = 1.04f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "DIEGO DJ",
            victoryQuote = "Aumenta o grave que essa surra foi no ritmo!",
            specialName = "SOLTA O GRAVE!",
            archetypeId = BodyArchetype.DJ.id,
            accessoryId = MemeAccessory.SUPER_AURA.id,
            photoPath = null,
            defaultAvatarIndex = 4,
            headScale = 1.12f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "SERGINHO MOTO BOY",
            victoryQuote = "Entreguei a lapada em menos de 30 minutos!",
            specialName = "GRAU NA ENTREGA",
            archetypeId = BodyArchetype.MOTOBOY.id,
            accessoryId = MemeAccessory.NONE.id,
            photoPath = null,
            defaultAvatarIndex = 5,
            headScale = 1.12f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "VEREADOR ALESSANDRO",
            victoryQuote = "Sessão encerrada com sucesso e unanimidade!",
            specialName = "PROJETO DE LEI",
            archetypeId = BodyArchetype.VEREADOR.id,
            accessoryId = MemeAccessory.NONE.id,
            photoPath = null,
            defaultAvatarIndex = 6,
            headScale = 1.12f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "Zé do Espeto",
            victoryQuote = "Quer mal passado ou na lapada?",
            specialName = "PICANHA METEÓRICA",
            archetypeId = BodyArchetype.CHURRASQUEIRO.id,
            accessoryId = MemeAccessory.MUSTACHE.id,
            photoPath = null,
            defaultAvatarIndex = 0,
            headScale = 1.1f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "Dona Clô",
            victoryQuote = "Te mandei um bom dia e uma chinelada!",
            specialName = "CHINELADA TELEGUIADA",
            archetypeId = BodyArchetype.TIA_DO_ZAP.id,
            accessoryId = MemeAccessory.ANGRY_BROWS.id,
            photoPath = null,
            defaultAvatarIndex = 1,
            headScale = 1.15f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "Beto Faria",
            victoryQuote = "Meu mindset não perde no primeiro round!",
            specialName = "RAIO DO BOLETO",
            archetypeId = BodyArchetype.FARIA_LIMER.id,
            accessoryId = MemeAccessory.THUG_GLASSES.id,
            photoPath = null,
            defaultAvatarIndex = 2,
            headScale = 1.1f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        ),
        FighterEntity(
            name = "Monstro Gema",
            victoryQuote = "Tá pago, frango! Hora do shake!",
            specialName = "WHEY EXPLODIDO",
            archetypeId = BodyArchetype.MAROMBA.id,
            accessoryId = MemeAccessory.SUPER_AURA.id,
            photoPath = null,
            defaultAvatarIndex = 3,
            headScale = 1.12f,
            headOffsetX = 0f,
            headOffsetY = 0f,
            bigHeadMode = true,
            isBuiltIn = true
        )
    )
}
