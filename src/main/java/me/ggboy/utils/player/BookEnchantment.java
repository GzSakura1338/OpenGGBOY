package me.ggboy.utils.player;
public enum BookEnchantment {
   BAO_HU("保护"),
   HUO_YAN_BAO_HU("火焰保护"),
   SHUAI_LUO_HUAN_CHONG("摔落缓冲"),
   BAO_ZHA_BAO_HU("爆炸保护"),
   TAN_SHE_WU_BAO_HU("弹射物保护"),
   SHEN_HAI_TAN_SUO_ZHE("深海探索者"),
   BING_SHUANG_XING_ZHE("冰霜行者"),
   JING_JI("荆棘"),
   SHUI_XIA_SU_JUE("水下速掘"),
   SHUI_XIA_HU_XI("水下呼吸"),
   BANG_DING_ZU_ZHOU("绑定诅咒"),
   FENG_LI("锋利"),
   WANG_LING_SHA_SHOU("亡灵杀手"),
   JIE_ZHI_SHA_SHOU("节肢杀手"),
   JI_TUI("击退"),
   HUO_YAN_FU_JIA("火焰附加"),
   QIANG_DUO("抢夺"),
   HENG_SAO_ZHI_REN("横扫之刃"),
   JI_LIU("激流"),
   ZHONG_CHENG("忠诚"),
   CHUAN_CI("穿刺"),
   YIN_LEI("引雷"),
   LI_LIANG("力量"),
   CHONG_JI("冲击"),
   HUO_SHI("火矢"),
   WU_XIAN("无限"),
   DUO_CHONG_SHE_JI("多重射击"),
   KUAI_SU_ZHUANG_TIAN("快速装填"),
   CHUAN_TOU("穿透"),
   FENG_BAO("风暴"),
   ZHI_MI("致密"),
   PO_JIA("破甲"),
   XIAO_LV("效率"),
   JING_ZHUN_CAI_JI("精准采集"),
   NAI_JIU("耐久"),
   SHI_YUN("时运"),
   HAI_ZHI_JUAN_GU("海之眷顾"),
   ER_DIAO("饵钓"),
   JING_YAN_XIU_BU("经验修补"),
   XIAO_SHI_ZU_ZHOU("消失诅咒"),
   TU_JIN("突进");

   public String displayName;

   private BookEnchantment(Object obj) {
      this.displayName = (String)obj;
   }
}
