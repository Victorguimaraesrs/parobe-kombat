package com.example.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.Difficulty
import com.example.data.Fighter
import com.example.data.ProjectileKind
import kotlin.math.abs
import kotlin.random.Random

enum class FighterAction {
    IDLE,
    WALK,
    JUMP,
    PUNCH,
    KICK,
    BLOCK,
    SPECIAL,
    TAUNT,
    HURT,
    KO
}

enum class MatchPhase {
    ROUND_INTRO,
    FIGHTING,
    ROUND_OVER,
    MATCH_OVER
}

@Immutable
data class FighterRuntime(
    val fighter: Fighter,
    val x: Float,
    val y: Float = 0f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facingRight: Boolean,
    val hp: Float = 100f,
    val maxHp: Float = 100f,
    val zoeira: Float = 25f,
    val action: FighterAction = FighterAction.IDLE,
    val actionTimer: Float = 0f,
    val actionDuration: Float = 0.01f,
    val hitDelivered: Boolean = false,
    val hitFlashTimer: Float = 0f,
    val comboCount: Int = 0,
    val comboTimer: Float = 0f,
    val roundsWon: Int = 0,
    val bubbleText: String? = null,
    val bubbleTimer: Float = 0f
) {
    val stateProgress: Float
        get() = (1f - (actionTimer / actionDuration.coerceAtLeast(0.01f))).coerceIn(0f, 1f)

    val mood: FaceMood
        get() = when (action) {
            FighterAction.KO -> FaceMood.KO
            FighterAction.HURT -> FaceMood.HURT
            FighterAction.PUNCH, FighterAction.KICK, FighterAction.SPECIAL -> FaceMood.ATTACK
            FighterAction.TAUNT -> FaceMood.TAUNT
            else -> FaceMood.NORMAL
        }
}

@Immutable
data class MemeProjectile(
    val id: Long,
    val ownerIsP1: Boolean,
    val kind: ProjectileKind,
    val x: Float,
    val y: Float,
    val vx: Float,
    val label: String
)

@Immutable
data class ComicPopup(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val scale: Float = 1f
)

@Immutable
data class HitSpark(
    val id: Long,
    val x: Float,
    val y: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class PlayerInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val block: Boolean = false,
    val jumpQueued: Boolean = false,
    val punchQueued: Boolean = false,
    val kickQueued: Boolean = false,
    val specialQueued: Boolean = false,
    val tauntQueued: Boolean = false
)

@Immutable
data class FightState(
    val p1: FighterRuntime,
    val p2: FighterRuntime,
    val difficulty: Difficulty = Difficulty.RAIZ,
    val roundNumber: Int = 1,
    val roundTimer: Float = 60f,
    val phase: MatchPhase = MatchPhase.ROUND_INTRO,
    val phaseTimer: Float = 1.8f,
    val bannerText: String = "ROUND 1",
    val projectiles: List<MemeProjectile> = emptyList(),
    val popups: List<ComicPopup> = emptyList(),
    val sparks: List<HitSpark> = emptyList(),
    val hitstopTimer: Float = 0f,
    val shakeIntensity: Float = 0f,
    val animTime: Float = 0f,
    val isPaused: Boolean = false,
    val winnerIsP1: Boolean? = null
)

class FightEngine(
    private val p1Fighter: Fighter,
    private val p2Fighter: Fighter,
    private val difficulty: Difficulty,
    private val onSfx: (SfxType) -> Unit,
    private val onHaptic: (strong: Boolean) -> Unit
) {
    private var nextId = 1L
    private var cpuDecisionTimer = 0.25f
    private var cpuDesiredMove = 0 // -1 left, 0 stay, 1 right, 2 block
    private val punchWords = listOf("POW!", "TAPA!", "TOMA!", "ZAP!", "VRAU!")
    private val kickWords = listOf("LAPADA!", "EITA!", "BUM!", "AI MEU JOELHO!", "VOADORA!")
    private val blockWords = listOf("BLOQ!", "NÃO HOJE!", "SEGURA!")

    var state: FightState = createInitialMatch()
        private set

    private fun createInitialMatch(): FightState {
        return FightState(
            p1 = FighterRuntime(fighter = p1Fighter, x = 0.26f, facingRight = true),
            p2 = FighterRuntime(fighter = p2Fighter, x = 0.74f, facingRight = false),
            difficulty = difficulty,
            roundNumber = 1,
            roundTimer = 60f,
            phase = MatchPhase.ROUND_INTRO,
            phaseTimer = 1.9f,
            bannerText = "ROUND 1"
        )
    }

    fun restartMatch() {
        cpuDecisionTimer = 0.25f
        cpuDesiredMove = 0
        state = createInitialMatch()
        onSfx(SfxType.ROUND_BELL)
    }

    fun setPaused(paused: Boolean) {
        state = state.copy(isPaused = paused)
    }

    fun step(rawDt: Float, p1Input: PlayerInput): FightState {
        val s = state
        if (s.isPaused) return s
        val dt = rawDt.coerceIn(0f, 0.05f)
        val newAnimTime = s.animTime + dt
        val decayedShake = (s.shakeIntensity - dt * 42f).coerceAtLeast(0f)

        // Update popups and sparks even during hitstop so screen feels alive
        val nextPopups = s.popups.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) null else p.copy(life = nl, y = p.y + dt * 0.14f)
        }
        val nextSparks = s.sparks.mapNotNull { sp ->
            val nl = sp.life - dt
            if (nl <= 0f) null else sp.copy(life = nl)
        }

        if (s.hitstopTimer > 0f) {
            state = s.copy(
                animTime = newAnimTime,
                hitstopTimer = (s.hitstopTimer - dt).coerceAtLeast(0f),
                shakeIntensity = decayedShake,
                popups = nextPopups,
                sparks = nextSparks
            )
            return state
        }

        var p1 = s.p1
        var p2 = s.p2
        var phase = s.phase
        var phaseTimer = s.phaseTimer
        var bannerText = s.bannerText
        var roundTimer = s.roundTimer
        var roundNumber = s.roundNumber
        var projectiles = s.projectiles
        val popups = nextPopups.toMutableList()
        val sparks = nextSparks.toMutableList()
        var hitstop = 0f
        var shake = decayedShake
        var winnerIsP1 = s.winnerIsP1

        when (phase) {
            MatchPhase.ROUND_INTRO -> {
                phaseTimer -= dt
                if (phaseTimer < 0.7f && bannerText != "LUTE!") {
                    bannerText = "LUTE!"
                    onSfx(SfxType.ROUND_BELL)
                }
                if (phaseTimer <= 0f) {
                    phase = MatchPhase.FIGHTING
                    bannerText = ""
                }
            }
            MatchPhase.FIGHTING -> {
                roundTimer = (roundTimer - dt).coerceAtLeast(0f)
                val cpuInput = computeCpuInput(dt, p2, p1, projectiles)

                p1 = updateFighter(dt, p1, p2, p1Input, isP1 = true)
                p2 = updateFighter(dt, p2, p1, cpuInput, isP1 = false)

                // Spawn projectiles at wind-up midpoint
                if (p1.action == FighterAction.SPECIAL && !p1.hitDelivered && p1.stateProgress >= 0.42f) {
                    p1 = p1.copy(hitDelivered = true)
                    val dir = if (p1.facingRight) 1f else -1f
                    projectiles = projectiles + MemeProjectile(
                        id = nextId++,
                        ownerIsP1 = true,
                        kind = p1.fighter.archetype.projectileKind,
                        x = (p1.x + dir * 0.09f).coerceIn(0.06f, 0.94f),
                        y = p1.y + 0.14f,
                        vx = dir * 0.78f,
                        label = p1.fighter.specialName
                    )
                    onSfx(SfxType.SPECIAL)
                    onHaptic(true)
                }
                if (p2.action == FighterAction.SPECIAL && !p2.hitDelivered && p2.stateProgress >= 0.42f) {
                    p2 = p2.copy(hitDelivered = true)
                    val dir = if (p2.facingRight) 1f else -1f
                    projectiles = projectiles + MemeProjectile(
                        id = nextId++,
                        ownerIsP1 = false,
                        kind = p2.fighter.archetype.projectileKind,
                        x = (p2.x + dir * 0.09f).coerceIn(0.06f, 0.94f),
                        y = p2.y + 0.14f,
                        vx = dir * 0.78f,
                        label = p2.fighter.specialName
                    )
                    onSfx(SfxType.SPECIAL)
                }

                // Resolve melee attacks
                val p1Hit = resolveMelee(p1, p2, popups, sparks)
                p1 = p1Hit.attacker
                p2 = p1Hit.defender
                if (p1Hit.hitstop > hitstop) hitstop = p1Hit.hitstop
                if (p1Hit.shake > shake) shake = p1Hit.shake

                val p2Hit = resolveMelee(p2, p1, popups, sparks)
                p2 = p2Hit.attacker
                p1 = p2Hit.defender
                if (p2Hit.hitstop > hitstop) hitstop = p2Hit.hitstop
                if (p2Hit.shake > shake) shake = p2Hit.shake

                // Move & resolve projectiles
                val remainingProjectiles = mutableListOf<MemeProjectile>()
                for (proj in projectiles) {
                    val nx = proj.x + proj.vx * dt
                    if (nx < 0.02f || nx > 0.98f) continue
                    val target = if (proj.ownerIsP1) p2 else p1
                    val distX = abs(nx - target.x)
                    val distY = abs(proj.y - (target.y + 0.14f))
                    if (distX < 0.075f && distY < 0.15f && target.action != FighterAction.KO) {
                        val isBlocked = target.action == FighterAction.BLOCK
                        val owner = if (proj.ownerIsP1) p1 else p2
                        val baseDmg = 15f + owner.fighter.archetype.power * 0.65f
                        val dmg = if (isBlocked) baseDmg * 0.28f else baseDmg
                        val kb = if (proj.vx > 0) 0.14f else -0.14f
                        val updatedTarget = target.copy(
                            hp = (target.hp - dmg).coerceAtLeast(0f),
                            x = (target.x + (if (isBlocked) kb * 0.3f else kb)).coerceIn(0.08f, 0.92f),
                            action = if (isBlocked) FighterAction.BLOCK else FighterAction.HURT,
                            actionTimer = if (isBlocked) 0.16f else 0.36f,
                            actionDuration = if (isBlocked) 0.16f else 0.36f,
                            hitFlashTimer = if (isBlocked) 0.08f else 0.20f,
                            zoeira = (target.zoeira + 8f).coerceAtMost(100f),
                            comboCount = 0
                        )
                        val updatedOwner = owner.copy(
                            comboCount = if (isBlocked) owner.comboCount else owner.comboCount + 1,
                            comboTimer = 2.0f
                        )
                        if (proj.ownerIsP1) {
                            p2 = updatedTarget; p1 = updatedOwner
                        } else {
                            p1 = updatedTarget; p2 = updatedOwner
                        }
                        popups += ComicPopup(
                            id = nextId++,
                            text = if (isBlocked) "DEFENDEU!" else proj.label.split(" ").first() + "!",
                            x = target.x,
                            y = target.y + 0.34f,
                            color = if (isBlocked) Color(0xFF00E5FF) else Color(0xFFFFD23F),
                            life = 0.85f,
                            maxLife = 0.85f,
                            scale = 1.25f
                        )
                        sparks += HitSpark(nextId++, nx, proj.y, Color(0xFFFFD23F), 0.32f, 0.32f)
                        hitstop = 0.085f
                        shake = if (isBlocked) 8f else 22f
                        onSfx(if (isBlocked) SfxType.BLOCK else SfxType.KICK)
                        onHaptic(!isBlocked)
                    } else {
                        remainingProjectiles += proj.copy(x = nx)
                    }
                }
                projectiles = remainingProjectiles

                // Keep pushbox separation & auto-face
                val sep = 0.115f
                if (abs(p1.x - p2.x) < sep && abs(p1.y - p2.y) < 0.16f) {
                    val push = (sep - abs(p1.x - p2.x)) / 2f
                    if (p1.x <= p2.x) {
                        p1 = p1.copy(x = (p1.x - push).coerceIn(0.08f, 0.92f))
                        p2 = p2.copy(x = (p2.x + push).coerceIn(0.08f, 0.92f))
                    } else {
                        p1 = p1.copy(x = (p1.x + push).coerceIn(0.08f, 0.92f))
                        p2 = p2.copy(x = (p2.x - push).coerceIn(0.08f, 0.92f))
                    }
                }
                if (p1.action != FighterAction.KO && p2.action != FighterAction.KO) {
                    p1 = p1.copy(facingRight = p1.x <= p2.x)
                    p2 = p2.copy(facingRight = p2.x < p1.x)
                }

                // Check K.O. or Time Over
                if (p1.hp <= 0f || p2.hp <= 0f || roundTimer <= 0f) {
                    val p1WonRound = when {
                        p2.hp <= 0f && p1.hp > 0f -> true
                        p1.hp <= 0f && p2.hp > 0f -> false
                        else -> p1.hp >= p2.hp
                    }
                    if (p1WonRound) {
                        p1 = p1.copy(roundsWon = p1.roundsWon + 1)
                        p2 = p2.copy(action = FighterAction.KO, actionTimer = 3f, actionDuration = 3f)
                    } else {
                        p2 = p2.copy(roundsWon = p2.roundsWon + 1)
                        p1 = p1.copy(action = FighterAction.KO, actionTimer = 3f, actionDuration = 3f)
                    }
                    bannerText = if (roundTimer <= 0f) "TEMPO!" else "K.O.!"
                    phase = MatchPhase.ROUND_OVER
                    phaseTimer = 2.1f
                    hitstop = 0.16f
                    shake = 26f
                    onSfx(SfxType.KO)
                    onHaptic(true)
                }
            }
            MatchPhase.ROUND_OVER -> {
                p1 = decayTimers(dt, p1)
                p2 = decayTimers(dt, p2)
                phaseTimer -= dt
                if (phaseTimer <= 0f) {
                    if (p1.roundsWon >= 2 || p2.roundsWon >= 2) {
                        winnerIsP1 = p1.roundsWon >= 2
                        phase = MatchPhase.MATCH_OVER
                        bannerText = if (winnerIsP1 == true) "VITÓRIA!" else "AMASSADO!"
                        onSfx(SfxType.VICTORY)
                    } else {
                        roundNumber += 1
                        p1 = FighterRuntime(
                            fighter = p1Fighter,
                            x = 0.26f,
                            facingRight = true,
                            roundsWon = p1.roundsWon,
                            zoeira = (p1.zoeira + 20f).coerceAtMost(100f)
                        )
                        p2 = FighterRuntime(
                            fighter = p2Fighter,
                            x = 0.74f,
                            facingRight = false,
                            roundsWon = p2.roundsWon,
                            zoeira = (p2.zoeira + 20f).coerceAtMost(100f)
                        )
                        projectiles = emptyList()
                        roundTimer = 60f
                        phase = MatchPhase.ROUND_INTRO
                        phaseTimer = 1.9f
                        bannerText = if (roundNumber == 3) "ROUND FINAL" else "ROUND $roundNumber"
                    }
                }
            }
            MatchPhase.MATCH_OVER -> {
                // Idle celebrate
            }
        }

        state = s.copy(
            p1 = p1,
            p2 = p2,
            roundNumber = roundNumber,
            roundTimer = roundTimer,
            phase = phase,
            phaseTimer = phaseTimer,
            bannerText = bannerText,
            projectiles = projectiles,
            popups = popups,
            sparks = sparks,
            hitstopTimer = hitstop,
            shakeIntensity = shake,
            animTime = newAnimTime,
            winnerIsP1 = winnerIsP1
        )
        return state
    }

    private fun decayTimers(dt: Float, f: FighterRuntime): FighterRuntime {
        val nextY = if (f.y > 0f || f.vy > 0f) {
            (f.y + f.vy * dt).coerceAtLeast(0f)
        } else 0f
        val nextVy = if (nextY > 0f) f.vy - 2.35f * dt else 0f
        return f.copy(
            y = nextY,
            vy = nextVy,
            hitFlashTimer = (f.hitFlashTimer - dt).coerceAtLeast(0f),
            comboTimer = (f.comboTimer - dt).coerceAtLeast(0f),
            comboCount = if (f.comboTimer - dt <= 0f) 0 else f.comboCount,
            bubbleTimer = (f.bubbleTimer - dt).coerceAtLeast(0f),
            bubbleText = if (f.bubbleTimer - dt <= 0f) null else f.bubbleText
        )
    }

    private fun updateFighter(
        dt: Float,
        self: FighterRuntime,
        opponent: FighterRuntime,
        input: PlayerInput,
        isP1: Boolean
    ): FighterRuntime {
        var f = decayTimers(dt, self)
        val moveSpeed = 0.34f + f.fighter.archetype.speed * 0.022f

        // Decrement active locked animation
        if (f.action == FighterAction.PUNCH ||
            f.action == FighterAction.KICK ||
            f.action == FighterAction.SPECIAL ||
            f.action == FighterAction.HURT ||
            f.action == FighterAction.TAUNT
        ) {
            val nt = f.actionTimer - dt
            if (nt > 0f) {
                return f.copy(actionTimer = nt)
            } else {
                f = f.copy(action = FighterAction.IDLE, actionTimer = 0f, hitDelivered = false)
            }
        }

        // Priority queued actions
        if (input.specialQueued && f.zoeira >= 100f) {
            return f.copy(
                action = FighterAction.SPECIAL,
                actionTimer = 0.48f,
                actionDuration = 0.48f,
                hitDelivered = false,
                zoeira = 0f,
                bubbleText = f.fighter.specialName + "!",
                bubbleTimer = 1.15f
            )
        }
        if (input.punchQueued) {
            onSfx(SfxType.BUTTON)
            return f.copy(
                action = FighterAction.PUNCH,
                actionTimer = 0.24f,
                actionDuration = 0.24f,
                hitDelivered = false
            )
        }
        if (input.kickQueued) {
            return f.copy(
                action = FighterAction.KICK,
                actionTimer = 0.36f,
                actionDuration = 0.36f,
                hitDelivered = false
            )
        }
        if (input.tauntQueued && f.y <= 0.01f) {
            val taunt = f.fighter.archetype.defaultTaunts.random()
            onSfx(SfxType.TAUNT)
            return f.copy(
                action = FighterAction.TAUNT,
                actionTimer = 0.65f,
                actionDuration = 0.65f,
                zoeira = (f.zoeira + 24f).coerceAtMost(100f),
                bubbleText = taunt,
                bubbleTimer = 1.25f
            )
        }
        if (input.jumpQueued && f.y <= 0.01f) {
            onSfx(SfxType.JUMP)
            f = f.copy(vy = 0.98f, action = FighterAction.JUMP)
        }

        // Movement or block
        val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
        return when {
            input.block && f.y <= 0.01f -> f.copy(action = FighterAction.BLOCK)
            moveDir != 0f -> {
                val nx = (f.x + moveDir * moveSpeed * dt).coerceIn(0.08f, 0.92f)
                f.copy(
                    x = nx,
                    action = if (f.y > 0.01f) FighterAction.JUMP else FighterAction.WALK,
                    zoeira = (f.zoeira + dt * 5f).coerceAtMost(100f)
                )
            }
            else -> {
                val passive = if (isP1) 3.5f else 3.2f
                f.copy(
                    action = if (f.y > 0.01f) FighterAction.JUMP else FighterAction.IDLE,
                    zoeira = (f.zoeira + dt * passive).coerceAtMost(100f)
                )
            }
        }
    }

    private data class MeleeResult(
        val attacker: FighterRuntime,
        val defender: FighterRuntime,
        val hitstop: Float,
        val shake: Float
    )

    private fun resolveMelee(
        attacker: FighterRuntime,
        defender: FighterRuntime,
        popups: MutableList<ComicPopup>,
        sparks: MutableList<HitSpark>
    ): MeleeResult {
        if (attacker.hitDelivered || defender.action == FighterAction.KO) {
            return MeleeResult(attacker, defender, 0f, 0f)
        }
        val isPunch = attacker.action == FighterAction.PUNCH
        val isKick = attacker.action == FighterAction.KICK
        if (!isPunch && !isKick) return MeleeResult(attacker, defender, 0f, 0f)
        if (attacker.stateProgress < 0.30f || attacker.stateProgress > 0.68f) {
            return MeleeResult(attacker, defender, 0f, 0f)
        }

        val reach = if (isKick) 0.21f else 0.175f
        val facingCorrect = if (attacker.facingRight) defender.x >= attacker.x - 0.03f else defender.x <= attacker.x + 0.03f
        val distX = abs(attacker.x - defender.x)
        val distY = abs(attacker.y - defender.y)

        if (!facingCorrect || distX > reach || distY > 0.20f) {
            return MeleeResult(attacker, defender, 0f, 0f)
        }

        val isBlocked = defender.action == FighterAction.BLOCK
        val baseDmg = if (isKick) {
            9f + attacker.fighter.archetype.power * 0.48f
        } else {
            5.5f + attacker.fighter.archetype.power * 0.32f
        }
        val dmg = if (isBlocked) baseDmg * 0.22f else baseDmg
        val knockDir = if (attacker.facingRight) 1f else -1f
        val knockback = if (isBlocked) 0.025f else if (isKick) 0.095f else 0.055f

        val nextCombo = if (isBlocked) attacker.comboCount else attacker.comboCount + 1
        val word = when {
            isBlocked -> blockWords.random()
            nextCombo >= 3 -> "COMBO x$nextCombo!"
            isKick -> kickWords.random()
            else -> punchWords.random()
        }
        val popupColor = when {
            isBlocked -> Color(0xFF00E5FF)
            nextCombo >= 3 -> Color(0xFFFF4FD8)
            isKick -> Color(0xFFFFD23F)
            else -> Color(0xFFFF7A00)
        }

        val impactX = (attacker.x + defender.x) / 2f
        val impactY = defender.y + 0.16f
        popups += ComicPopup(
            id = nextId++,
            text = word,
            x = impactX,
            y = impactY + 0.16f,
            color = popupColor,
            life = 0.65f,
            maxLife = 0.65f,
            scale = if (isKick || nextCombo >= 3) 1.22f else 1.0f
        )
        sparks += HitSpark(nextId++, impactX, impactY, popupColor, 0.24f, 0.24f)

        onSfx(
            when {
                isBlocked -> SfxType.BLOCK
                isKick -> SfxType.KICK
                else -> SfxType.PUNCH
            }
        )
        onHaptic(isKick && !isBlocked)

        val newAttacker = attacker.copy(
            hitDelivered = true,
            zoeira = (attacker.zoeira + (if (isKick) 16f else 11f)).coerceAtMost(100f),
            comboCount = nextCombo,
            comboTimer = 1.9f
        )
        val newDefender = defender.copy(
            hp = (defender.hp - dmg).coerceAtLeast(0f),
            x = (defender.x + knockDir * knockback).coerceIn(0.08f, 0.92f),
            action = if (isBlocked) FighterAction.BLOCK else FighterAction.HURT,
            actionTimer = if (isBlocked) 0.14f else if (isKick) 0.30f else 0.20f,
            actionDuration = if (isBlocked) 0.14f else if (isKick) 0.30f else 0.20f,
            hitFlashTimer = if (isBlocked) 0.06f else 0.15f,
            zoeira = (defender.zoeira + 6f).coerceAtMost(100f),
            comboCount = if (isBlocked) defender.comboCount else 0
        )

        return MeleeResult(
            attacker = newAttacker,
            defender = newDefender,
            hitstop = if (isBlocked) 0.03f else if (isKick) 0.07f else 0.045f,
            shake = if (isBlocked) 5f else if (isKick) 16f else 9f
        )
    }

    private fun computeCpuInput(
        dt: Float,
        cpu: FighterRuntime,
        player: FighterRuntime,
        projectiles: List<MemeProjectile>
    ): PlayerInput {
        val incomingProj = projectiles.any { it.ownerIsP1 && abs(it.x - cpu.x) < 0.24f }
        if (incomingProj && Random.nextFloat() < difficulty.blockChance * 0.45f) {
            return PlayerInput(jumpQueued = true)
        }
        if (incomingProj && Random.nextFloat() < difficulty.blockChance) {
            return PlayerInput(block = true)
        }

        cpuDecisionTimer -= dt
        var punch = false
        var kick = false
        var special = false
        var jump = false
        var taunt = false

        val dist = abs(cpu.x - player.x)
        if (cpuDecisionTimer <= 0f) {
            cpuDecisionTimer = difficulty.reactionDelay * (0.75f + Random.nextFloat() * 0.6f)
            val r = Random.nextFloat()
            when {
                cpu.zoeira >= 100f && r < difficulty.aggression -> {
                    special = true
                    cpuDesiredMove = 0
                }
                dist < 0.19f -> {
                    when {
                        r < difficulty.aggression * 0.45f -> punch = true
                        r < difficulty.aggression * 0.85f -> kick = true
                        r < difficulty.aggression * 0.85f + difficulty.blockChance -> cpuDesiredMove = 2
                        else -> cpuDesiredMove = if (cpu.x < player.x) -1 else 1
                    }
                }
                dist < 0.36f && r < 0.12f -> {
                    jump = true
                    cpuDesiredMove = if (cpu.x < player.x) 1 else -1
                }
                dist > 0.42f && r < 0.08f && cpu.zoeira < 80f -> {
                    taunt = true
                    cpuDesiredMove = 0
                }
                else -> {
                    cpuDesiredMove = if (player.x > cpu.x) 1 else -1
                }
            }
        }

        return PlayerInput(
            left = cpuDesiredMove == -1,
            right = cpuDesiredMove == 1,
            block = cpuDesiredMove == 2,
            jumpQueued = jump,
            punchQueued = punch,
            kickQueued = kick,
            specialQueued = special,
            tauntQueued = taunt
        )
    }
}
