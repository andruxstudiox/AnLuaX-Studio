local bindClass = luajava.bindClass
local CoordinatorLayout = bindClass "androidx.coordinatorlayout.widget.CoordinatorLayout"
local AppBarLayout = bindClass "com.google.android.material.appbar.AppBarLayout"
local MaterialToolbar = bindClass "com.google.android.material.appbar.MaterialToolbar"
local LinearLayoutCompat = bindClass "androidx.appcompat.widget.LinearLayoutCompat"
local NestedScrollView = bindClass "androidx.core.widget.NestedScrollView"
local FrameLayout = bindClass "android.widget.FrameLayout"
local Colors = require "Colors"

-- Material 3 Expressive shell
return {
  CoordinatorLayout,
  layout_width = -1,
  layout_height = -1,
  backgroundColor = Colors.colorSurface,
  {
    AppBarLayout,
    fitsSystemWindows = true,
    layout_width = -1,
    backgroundColor = Colors.colorPrimaryContainer,
    elevation = "0dp",
    {
      MaterialToolbar,
      id = "toolbar",
      layout_width = -1,
      layout_height = actionBarSize() + dp2px(8),
      backgroundColor = Colors.colorPrimaryContainer,
      title = "布局助手",
      subtitle = "Material 3 Expressive",
      layout_scrollFlags = 0,
      elevation = "0dp",
    },
  },
  {
    NestedScrollView,
    layout_width = -1,
    layout_height = -1,
    layout_behavior = "appbar_scrolling_view_behavior",
    fillViewport = true,
    {
      LinearLayoutCompat,
      orientation = "vertical",
      layout_width = -1,
      layout_height = -1,
      padding = "16dp",
      {
        FrameLayout,
        layout_width = -1,
        layout_height = -1,
        layout_weight = 1,
        padding = "16dp",
        backgroundColor = Colors.colorSurfaceContainerLow,
        elevation = "1dp",
        id = "root",
      },
    },
  },
}
