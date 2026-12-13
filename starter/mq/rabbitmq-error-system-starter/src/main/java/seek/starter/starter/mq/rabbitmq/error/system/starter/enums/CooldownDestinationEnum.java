package seek.starter.starter.mq.rabbitmq.error.system.starter.enums;

public class CooldownDestinationEnum {
    private static final String Cooldown_Destination = "seek.starter.starter.mq.rabbitmq.error.system.starter.config.cooldown.";
    private static final String Error_Message=Cooldown_Destination+"error-message.";
    private static final String Error_Handle_Rule=Cooldown_Destination+"error-handle-rule.";
    private static final String Login=Cooldown_Destination+"login.";

    public static final String Error_Message_List=Error_Message+"list";
    public static final String Error_Message_Seek=Error_Message+"seek";
    public static final String Error_Message_List_By_Count=Error_Message+"list-by-count";
    public static final String Error_Message_Count=Error_Message+"count";

    public static final String Error_Handle_Rule_Add=Error_Handle_Rule+"add";
    public static final String Error_Handle_Rule_List=Error_Handle_Rule+"list";
    public static final String Error_Handle_Rule_List_By_Count=Error_Handle_Rule+"list-by-count";
    public static final String Error_Handle_Rule_Seek=Error_Handle_Rule+"seek";
    public static final String Error_Handle_Rule_Update=Error_Handle_Rule+"update";
    public static final String Error_Handle_Rule_Default=Error_Handle_Rule+"default";

    public static final String Login_Login=Error_Handle_Rule+"login";
}
