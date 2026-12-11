# iFruit OS product additions for Redmi Note 8 (ginkgo).
#
# Inherit this file from device/xiaomi/ginkgo/lineage_ginkgo.mk.
# Trebuchet is removed so iFruitShell is the only normal HOME activity.

PRODUCT_PACKAGES += \
    iFruitShell

PRODUCT_PACKAGES -= \
    Launcher3QuickStep \
    Launcher3QuickStepGo \
    Launcher3Overlay
