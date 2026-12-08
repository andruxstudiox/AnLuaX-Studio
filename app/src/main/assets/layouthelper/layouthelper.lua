local bindClass = luajava.bindClass
local CoordinatorLayout = bindClass "androidx.coordinatorlayout.widget.CoordinatorLayout"
local AppBarLayout = bindClass "com.google.android.material.appbar.AppBarLayout"
local MaterialToolbar = bindClass "com.google.android.material.appbar.MaterialToolbar"
local LinearLayoutCompat = bindClass "androidx.appcompat.widget.LinearLayoutCompat"
local NestedScrollView = bindClass "androidx.core.widget.NestedScrollView"
local FrameLayout = bindClass "android.widget.FrameLayout"
local Colors = require "Colors"

-- Material 3 Expressive shell (safe widgets for loadlayout)
return {
  CoordinatorLayout,
  layout_width = -1,
  layout_height = -1,
  backgroundColor = Colors.colorSurface,
  {
    AppBarLayout,
    fitsSystemWindows = true,
    layout_width = -1,
    backgroundColor = Colors.colorSurface,
    elevation = "0dp",
    {
      MaterialToolbar,
      id = "toolbar",
      layout_width = -1,
      layout_height = actionBarSize() + dp2px(12),
      backgroundColor = Colors.colorPrimaryContainer,
      title = "布局助手",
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
        padding = "12dp",
        backgroundColor = Colors.colorSurfaceContainerLow,
        id = "root",
      },
    },
  },
}
