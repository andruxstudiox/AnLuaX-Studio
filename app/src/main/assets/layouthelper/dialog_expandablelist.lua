local bindClass = luajava.bindClass
local LinearLayoutCompat = bindClass "androidx.appcompat.widget.LinearLayoutCompat"
local AppCompatTextView = bindClass "androidx.appcompat.widget.AppCompatTextView"
local ExpandableListView = bindClass "android.widget.ExpandableListView"
local BottomSheetDragHandleView = bindClass "com.google.android.material.bottomsheet.BottomSheetDragHandleView"
local Typeface = bindClass "android.graphics.Typeface"
local Colors = require "Colors"

local function prepareListView(id)
  return id.setDividerHeight(0)
  .setFastScrollEnabled(false)
  .setVerticalScrollBarEnabled(false)
  .setHorizontalScrollBarEnabled(false)
  .setOverScrollMode(2)
  .setPadding(dp2px(8), 0, dp2px(8), dp2px(24))
  .setClipToPadding(false)
end

return {
  LinearLayoutCompat,
  orientation = "vertical",
  layout_width = -1,
  layout_height = -1,
  gravity = "center",
  id = "mViewParent",
  backgroundColor = Colors.colorSurfaceContainer,
  {
    BottomSheetDragHandleView,
    layout_width = -1,
  },
  {
    AppCompatTextView,
    layout_marginBottom = "4dp",
    layout_marginTop = "4dp",
    layout_marginLeft = "24dp",
    layout_marginRight = "24dp",
    gravity = "start|center",
    textSize = "22sp",
    Typeface = Typeface.DEFAULT_BOLD,
    textColor = Colors.colorOnSurface,
    id = "mDialogTitle"
  },
  {
    AppCompatTextView,
    layout_marginBottom = "12dp",
    layout_marginLeft = "24dp",
    layout_marginRight = "24dp",
    gravity = "start",
    textSize = "13sp",
    textColor = Colors.colorOnSurfaceVariant,
    text = "展开分类选择控件 · Material 3 Expressive",
  },
  {
    function(v)
      return prepareListView(ExpandableListView(v))
    end,
    layout_margin = "8dp",
    layout_width = -1,
    nestedScrollingEnabled = true,
    id = "mDialogListView",
  }
}
