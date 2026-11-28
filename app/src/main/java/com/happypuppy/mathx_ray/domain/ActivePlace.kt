package com.happypuppy.mathx_ray.domain

internal enum class SpotlightLevel { None, Secondary, Primary }

internal data class ActiveColumns(
    val primary: MathPlace? = null,
    val secondary: MathPlace? = null,
) {
    fun levelFor(place: MathPlace): SpotlightLevel = when (place) {
        primary -> SpotlightLevel.Primary
        secondary -> SpotlightLevel.Secondary
        else -> SpotlightLevel.None
    }
}

internal fun Stage.activeColumns(acrossZero: Boolean = false): ActiveColumns = when (this) {
    Stage.Start, Stage.Finish -> ActiveColumns()
    Stage.UngroupOnes -> ActiveColumns(
        primary = MathPlace.Ones,
        secondary = if (acrossZero) MathPlace.Hundreds else MathPlace.Tens,
    )
    Stage.UngroupHundredsForOnes -> ActiveColumns(
        primary = MathPlace.Tens,
        secondary = MathPlace.Hundreds,
    )
    Stage.SubtractOnes -> ActiveColumns(primary = MathPlace.Ones)
    Stage.UngroupTens -> ActiveColumns(
        primary = MathPlace.Tens,
        secondary = MathPlace.Hundreds,
    )
}

internal fun AdditionStage.activeColumns(state: AdditionDisplayState): ActiveColumns = when (this) {
    AdditionStage.Start, AdditionStage.Finish -> ActiveColumns()
    AdditionStage.AddOnes -> ActiveColumns(
        primary = MathPlace.Ones,
        secondary = if (state.showCarryToTens) MathPlace.Tens else null,
    )
    AdditionStage.AddTens -> ActiveColumns(
        primary = MathPlace.Tens,
        secondary = if (state.showCarryToHundreds) MathPlace.Hundreds else null,
    )
    AdditionStage.AddHundreds -> ActiveColumns(
        primary = MathPlace.Hundreds,
        secondary = if (state.showCarryToThousands) MathPlace.Thousands else null,
    )
}
