package ai.opencode.feature.settings.connection

import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object ConnectionScopeApi33 {
    private val shader = RuntimeShader(ConnectionScopeShaders.CONNECTION_SCOPE_FRAGMENT)
    private val brush = ShaderBrush(shader)

    fun draw(
        scope: DrawScope,
        grid: DotScopeGrid,
        field: BitmapShader,
        trace: Pair<ScopeColor, ScopeColor>,
        palette: ScopePalette,
        dark: Boolean,
        highContrast: Boolean,
    ) {
        shader.setInputShader("field", field)
        val (main, mainCore) = trace
        shader.setFloatUniform("grid", grid.pitch, grid.columns.toFloat(), grid.rows.toFloat(), grid.scale)
        shader.setFloatUniform("origin", grid.originX, grid.originY, grid.width, grid.height)
        shader.setFloatUniform("state", if (dark) 1f else 0f, if (highContrast) 1.3f else 1f, ConnectionScopeRenderer.FIELD_SCALE, 0f)
        shader.setFloatUniform("window", ConnectionScopeRenderer.windowInset, ConnectionScopeRenderer.windowFade, ConnectionScopeRenderer.windowInset, ConnectionScopeRenderer.cornerRadius)
        shader.setFloatUniform("mainTint", main.r, main.g, main.b, main.a)
        shader.setFloatUniform("mainCore", mainCore.r, mainCore.g, mainCore.b, mainCore.a)
        shader.setFloatUniform("alertTint", palette.alert.r, palette.alert.g, palette.alert.b, palette.alert.a)
        shader.setFloatUniform("alertCore", palette.alertCore.r, palette.alertCore.g, palette.alertCore.b, palette.alertCore.a)
        scope.drawRect(brush)
    }
}
