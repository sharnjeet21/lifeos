package com.lifeos.data.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lifeos.domain.model.*
import com.lifeos.domain.model.InsightPriority
import com.lifeos.domain.model.SocialInsightType
import java.lang.reflect.Type
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromInstant(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun toInstant(epochMilli: Long?): Instant? = epochMilli?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? = date?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

    @TypeConverter
    fun toLocalDate(epochMilli: Long?): LocalDate? = epochMilli?.let {
        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): Long? = dateTime?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

    @TypeConverter
    fun toLocalDateTime(epochMilli: Long?): LocalDateTime? = epochMilli?.let {
        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
    }

    @TypeConverter
    fun fromContextType(type: ContextType?): String? = type?.name

    @TypeConverter
    fun toContextType(name: String?): ContextType? = name?.let { ContextType.valueOf(it) }

    @TypeConverter
    fun fromActivityType(type: ActivityType?): String? = type?.name

    @TypeConverter
    fun toActivityType(name: String?): ActivityType? = name?.let { ActivityType.valueOf(it) }

    @TypeConverter
    fun fromHealthMetricType(type: HealthMetricType?): String? = type?.name

    @TypeConverter
    fun toHealthMetricType(name: String?): HealthMetricType? = name?.let { HealthMetricType.valueOf(it) }

    @TypeConverter
    fun fromTransactionCategory(cat: TransactionCategory?): String? = cat?.name

    @TypeConverter
    fun toTransactionCategory(name: String?): TransactionCategory? = name?.let { TransactionCategory.valueOf(it) }

    @TypeConverter
    fun fromTransactionType(type: TransactionType?): String? = type?.name

    @TypeConverter
    fun toTransactionType(name: String?): TransactionType? = name?.let { TransactionType.valueOf(it) }

    @TypeConverter
    fun fromInvestmentType(type: InvestmentType?): String? = type?.name

    @TypeConverter
    fun toInvestmentType(name: String?): InvestmentType? = name?.let { InvestmentType.valueOf(it) }

    @TypeConverter
    fun fromMeditationType(type: MeditationType?): String? = type?.name

    @TypeConverter
    fun toMeditationType(name: String?): MeditationType? = name?.let { MeditationType.valueOf(it) }

    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty?): String? = difficulty?.name

    @TypeConverter
    fun toDifficulty(name: String?): Difficulty? = name?.let { Difficulty.valueOf(it) }

    @TypeConverter
    fun fromProgramCategory(category: ProgramCategory?): String? = category?.name

    @TypeConverter
    fun toProgramCategory(name: String?): ProgramCategory? = name?.let { ProgramCategory.valueOf(it) }

    @TypeConverter
    fun fromHrvSource(source: HrvSource?): String? = source?.name

    @TypeConverter
    fun toHrvSource(name: String?): HrvSource? = name?.let { HrvSource.valueOf(it) }

    @TypeConverter
    fun fromReminderType(type: ReminderType?): String? = type?.name

    @TypeConverter
    fun toReminderType(name: String?): ReminderType? = name?.let { ReminderType.valueOf(it) }

    @TypeConverter
    fun fromSoundCategory(category: SoundCategory?): String? = category?.name

    @TypeConverter
    fun toSoundCategory(name: String?): SoundCategory? = name?.let { SoundCategory.valueOf(it) }

    @TypeConverter
    fun fromMood(mood: Mood?): String? = mood?.name

    @TypeConverter
    fun toMood(name: String?): Mood? = name?.let { Mood.valueOf(it) }

    @TypeConverter
    fun fromAutomationTrigger(trigger: AutomationTrigger?): String? = trigger?.name

    @TypeConverter
    fun toAutomationTrigger(name: String?): AutomationTrigger? = name?.let { AutomationTrigger.valueOf(it) }

    @TypeConverter
    fun fromAutomationAction(action: AutomationAction?): String? = action?.name

    @TypeConverter
    fun toAutomationAction(name: String?): AutomationAction? = name?.let { AutomationAction.valueOf(it) }

    @TypeConverter
    fun fromStringList(list: List<String>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringList(json: String?): List<String>? = json?.let {
        val type = object : TypeToken<List<String>>() {}.type
        gson.fromJson<List<String>>(it, type)
    }

    @TypeConverter
    fun fromStringMap(map: Map<String, String>?): String? = map?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringMap(json: String?): Map<String, String>? = json?.let {
        val type = object : TypeToken<Map<String, String>>() {}.type
        gson.fromJson<Map<String, String>>(it, type)
    }

    @TypeConverter
    fun fromFloatArray(array: FloatArray?): String? = array?.let { gson.toJson(it) }

    @TypeConverter
    fun toFloatArray(json: String?): FloatArray? = json?.let {
        gson.fromJson(it, FloatArray::class.java)
    }

    @TypeConverter
    fun fromDoubleArray(array: DoubleArray?): String? = array?.let { gson.toJson(it) }

    @TypeConverter
    fun toDoubleArray(json: String?): DoubleArray? = json?.let {
        gson.fromJson(it, DoubleArray::class.java)
    }

    @TypeConverter
    fun fromIntList(list: List<Int>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toIntList(json: String?): List<Int>? = json?.let {
        val type = object : TypeToken<List<Int>>() {}.type
        gson.fromJson<List<Int>>(it, type)
    }

    @TypeConverter
    fun fromFloatMap(map: Map<String, Float>?): String? = map?.let { gson.toJson(it) }

    @TypeConverter
    fun toFloatMap(json: String?): Map<String, Float>? = json?.let {
        val type = object : TypeToken<Map<String, Float>>() {}.type
        gson.fromJson<Map<String, Float>>(it, type)
    }

    @TypeConverter
    fun fromInsightPriority(priority: InsightPriority?): String? = priority?.name

    @TypeConverter
    fun toInsightPriority(name: String?): InsightPriority? = name?.let { InsightPriority.valueOf(it) }

    @TypeConverter
    fun fromSocialInsightType(type: SocialInsightType?): String? = type?.name

    @TypeConverter
    fun toSocialInsightType(name: String?): SocialInsightType? = name?.let { SocialInsightType.valueOf(it) }

    @TypeConverter
    fun fromSpecialDateType(type: SpecialDateType?): String? = type?.name

    @TypeConverter
    fun toSpecialDateType(name: String?): SpecialDateType? = name?.let { SpecialDateType.valueOf(it) }

    @TypeConverter
    fun fromAttendeeStatus(status: AttendeeStatus?): String? = status?.name

    @TypeConverter
    fun toAttendeeStatus(name: String?): AttendeeStatus? = name?.let { AttendeeStatus.valueOf(it) }

    @TypeConverter
    fun fromBackupStatus(type: BackupStatus?): String? = type?.name

    @TypeConverter
    fun toBackupStatus(name: String?): BackupStatus? = name?.let { BackupStatus.valueOf(it) }

    @TypeConverter
    fun fromSyncState(state: SyncState?): String? = state?.name

    @TypeConverter
    fun toSyncState(name: String?): SyncState? = name?.let { SyncState.valueOf(it) }

    @TypeConverter
    fun fromRestoreStatus(status: RestoreStatus?): String? = status?.name

    @TypeConverter
    fun toRestoreStatus(name: String?): RestoreStatus? = name?.let { RestoreStatus.valueOf(it) }

    @TypeConverter
    fun fromRestoreType(type: RestoreType?): String? = type?.name

    @TypeConverter
    fun toRestoreType(name: String?): RestoreType? = name?.let { RestoreType.valueOf(it) }

    @TypeConverter
    fun fromDeviceCapabilityList(list: List<DeviceCapability>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toDeviceCapabilityList(json: String?): List<DeviceCapability>? = json?.let {
        val type = object : TypeToken<List<DeviceCapability>>() {}.type
        gson.fromJson<List<DeviceCapability>>(it, type)
    }

    @TypeConverter
    fun fromAttendeeList(list: List<Attendee>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toAttendeeList(json: String?): List<Attendee>? = json?.let {
        val type = object : TypeToken<List<Attendee>>() {}.type
        gson.fromJson<List<Attendee>>(it, type)
    }

    @TypeConverter
    fun fromAutomationActionList(list: List<AutomationAction>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toAutomationActionList(json: String?): List<AutomationAction>? = json?.let {
        val type = object : TypeToken<List<AutomationAction>>() {}.type
        gson.fromJson<List<AutomationAction>>(it, type)
    }

    @TypeConverter
    fun fromMapStringStringList(list: List<Map<String, String>>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toMapStringStringList(json: String?): List<Map<String, String>>? = json?.let {
        val type = object : TypeToken<List<Map<String, String>>>() {}.type
        gson.fromJson<List<Map<String, String>>>(it, type)
    }

    @TypeConverter
    fun fromSleepStageList(list: List<SleepStage>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toSleepStageList(json: String?): List<SleepStage>? = json?.let {
        val type = object : TypeToken<List<SleepStage>>() {}.type
        gson.fromJson<List<SleepStage>>(it, type)
    }

    @TypeConverter
    fun fromGpsPointList(list: List<GpsPoint>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toGpsPointList(json: String?): List<GpsPoint>? = json?.let {
        val type = object : TypeToken<List<GpsPoint>>() {}.type
        gson.fromJson<List<GpsPoint>>(it, type)
    }

    @TypeConverter
    fun fromAICitationList(list: List<AICitation>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toAICitationList(json: String?): List<AICitation>? = json?.let {
        val type = object : TypeToken<List<AICitation>>() {}.type
        gson.fromJson<List<AICitation>>(it, type)
    }

    @TypeConverter
    fun fromAIVectorEntryList(list: List<AIVectorEntry>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter
    fun toAIVectorEntryList(json: String?): List<AIVectorEntry>? = json?.let {
        val type = object : TypeToken<List<AIVectorEntry>>() {}.type
        gson.fromJson<List<AIVectorEntry>>(it, type)
    }

    @TypeConverter
    fun fromTripStatus(status: TripStatus?): String? = status?.name

    @TypeConverter
    fun toTripStatus(name: String?): TripStatus? = name?.let { TripStatus.valueOf(it) }

    @TypeConverter
    fun fromHomeMode(mode: HomeMode?): String? = mode?.let { gson.toJson(it) }

    @TypeConverter
    fun toHomeMode(json: String?): HomeMode? = json?.let { gson.fromJson(it, HomeMode::class.java) }

    @TypeConverter
    fun fromEnergyPeriod(period: EnergyPeriod?): String? = period?.name

    @TypeConverter
    fun toEnergyPeriod(name: String?): EnergyPeriod? = name?.let { EnergyPeriod.valueOf(it) }

    @TypeConverter
    fun fromMatterNetwork(network: MatterNetwork?): String? = network?.let { gson.toJson(it) }

    @TypeConverter
    fun toMatterNetwork(json: String?): MatterNetwork? = json?.let { gson.fromJson(it, MatterNetwork::class.java) }

    @TypeConverter
    fun fromCloudProvider(provider: CloudProvider?): String? = provider?.name

    @TypeConverter
    fun toCloudProvider(name: String?): CloudProvider? = name?.let { CloudProvider.valueOf(it) }

    @TypeConverter
    fun fromChatRole(role: ChatRole?): String? = role?.name

    @TypeConverter
    fun toChatRole(name: String?): ChatRole? = name?.let { ChatRole.valueOf(it) }

    @TypeConverter
    fun fromVectorSourceType(source: VectorSourceType?): String? = source?.name

    @TypeConverter
    fun toVectorSourceType(name: String?): VectorSourceType? = name?.let { VectorSourceType.valueOf(it) }

    @TypeConverter
    fun fromSceneDeviceState(state: SceneDeviceState?): String? = state?.let { gson.toJson(it) }

    @TypeConverter
    fun toSceneDeviceState(json: String?): SceneDeviceState? = json?.let { gson.fromJson(it, SceneDeviceState::class.java) }

    @TypeConverter
    fun fromSuggestionReason(reason: SuggestionReason?): String? = reason?.name

    @TypeConverter
    fun toSuggestionReason(name: String?): SuggestionReason? = name?.let { SuggestionReason.valueOf(it) }

    @TypeConverter
    fun fromTravelMode(mode: TravelMode?): String? = mode?.name

    @TypeConverter
    fun toTravelMode(name: String?): TravelMode? = name?.let { TravelMode.valueOf(it) }

    @TypeConverter
    fun fromExpenseCategory(category: ExpenseCategory?): String? = category?.name

    @TypeConverter
    fun toExpenseCategory(name: String?): ExpenseCategory? = name?.let { ExpenseCategory.valueOf(it) }

    @TypeConverter
    fun fromPackingCategory(category: PackingCategory?): String? = category?.name

    @TypeConverter
    fun toPackingCategory(name: String?): PackingCategory? = name?.let { PackingCategory.valueOf(it) }

    @TypeConverter
    fun fromIntegrityStatus(status: IntegrityStatus?): String? = status?.name

    @TypeConverter
    fun toIntegrityStatus(name: String?): IntegrityStatus? = name?.let { IntegrityStatus.valueOf(it) }

    @TypeConverter
    fun fromCloudSyncStatus(status: CloudSyncStatus?): String? = status?.let { gson.toJson(it) }

    @TypeConverter
    fun toCloudSyncStatus(json: String?): CloudSyncStatus? = json?.let { gson.fromJson(it, CloudSyncStatus::class.java) }

    @TypeConverter
    fun fromFocusState(state: FocusState?): String? = state?.let { gson.toJson(it) }

    @TypeConverter
    fun toFocusState(json: String?): FocusState? = json?.let { gson.fromJson(it, FocusState::class.java) }

    @TypeConverter
    fun fromSleepStageType(stage: SleepStageType?): String? = stage?.name

    @TypeConverter
    fun toSleepStageType(name: String?): SleepStageType? = name?.let { SleepStageType.valueOf(it) }

    @TypeConverter
    fun fromInteractionMood(mood: InteractionMood?): String? = mood?.name

    @TypeConverter
    fun toInteractionMood(name: String?): InteractionMood? = name?.let { InteractionMood.valueOf(it) }

    @TypeConverter
    fun fromInteractionDirection(direction: InteractionDirection?): String? = direction?.name

    @TypeConverter
    fun toInteractionDirection(name: String?): InteractionDirection? = name?.let { InteractionDirection.valueOf(it) }

    @TypeConverter
    fun fromRelationshipTier(tier: RelationshipTier?): String? = tier?.name

    @TypeConverter
    fun toRelationshipTier(name: String?): RelationshipTier? = name?.let { RelationshipTier.valueOf(it) }

    @TypeConverter
    fun fromScoreTrend(trend: ScoreTrend?): String? = trend?.name

    @TypeConverter
    fun toScoreTrend(name: String?): ScoreTrend? = name?.let { ScoreTrend.valueOf(it) }

    @TypeConverter
    fun fromFocusPhase(phase: FocusPhase?): String? = phase?.name

    @TypeConverter
    fun toFocusPhase(name: String?): FocusPhase? = name?.let { FocusPhase.valueOf(it) }

    @TypeConverter
    fun fromEmailType(type: EmailType?): String? = type?.name

    @TypeConverter
    fun toEmailType(name: String?): EmailType? = name?.let { EmailType.valueOf(it) }

    @TypeConverter
    fun fromPhoneType(type: PhoneType?): String? = type?.name

    @TypeConverter
    fun toPhoneType(name: String?): PhoneType? = name?.let { PhoneType.valueOf(it) }

    @TypeConverter
    fun fromAddressType(type: AddressType?): String? = type?.name

    @TypeConverter
    fun toAddressType(name: String?): AddressType? = name?.let { AddressType.valueOf(it) }

    @TypeConverter
    fun fromConflictSeverity(severity: ConflictSeverity?): String? = severity?.name

    @TypeConverter
    fun toConflictSeverity(name: String?): ConflictSeverity? = name?.let { ConflictSeverity.valueOf(it) }

    @TypeConverter
    fun fromConflictType(type: ConflictType?): String? = type?.name

    @TypeConverter
    fun toConflictType(name: String?): ConflictType? = name?.let { ConflictType.valueOf(it) }

    @TypeConverter
    fun fromSchedulingType(type: ScheduleType?): String? = type?.name

    @TypeConverter
    fun toSchedulingType(name: String?): ScheduleType? = name?.let { ScheduleType.valueOf(it) }

    @TypeConverter
    fun fromNodeStatus(status: NodeStatus?): String? = status?.name

    @TypeConverter
    fun toNodeStatus(name: String?): NodeStatus? = name?.let { NodeStatus.valueOf(it) }

    @TypeConverter
    fun fromSkillCategory(category: SkillCategory?): String? = category?.name

    @TypeConverter
    fun toSkillCategory(name: String?): SkillCategory? = name?.let { SkillCategory.valueOf(it) }

    @TypeConverter
    fun fromCardDifficulty(difficulty: CardDifficulty?): String? = difficulty?.name

    @TypeConverter
    fun toCardDifficulty(name: String?): CardDifficulty? = name?.let { CardDifficulty.valueOf(it) }

    @TypeConverter
    fun fromLeechAction(action: LeechAction?): String? = action?.name

    @TypeConverter
    fun toLeechAction(name: String?): LeechAction? = name?.let { LeechAction.valueOf(it) }

    @TypeConverter
    fun fromSOSTriggerMethod(method: SOSTriggerMethod?): String? = method?.name

    @TypeConverter
    fun toSOSTriggerMethod(name: String?): SOSTriggerMethod? = name?.let { SOSTriggerMethod.valueOf(it) }

    @TypeConverter
    fun fromFallSensitivity(sensitivity: FallSensitivity?): String? = sensitivity?.name

    @TypeConverter
    fun toFallSensitivity(name: String?): FallSensitivity? = name?.let { FallSensitivity.valueOf(it) }

    @TypeConverter
    fun fromThemeMode(mode: ThemeMode?): String? = mode?.name

    @TypeConverter
    fun toThemeMode(name: String?): ThemeMode? = name?.let { ThemeMode.valueOf(it) }

    @TypeConverter
    fun fromTrafficLevel(level: TrafficLevel?): String? = level?.name

    @TypeConverter
    fun toTrafficLevel(name: String?): TrafficLevel? = name?.let { TrafficLevel.valueOf(it) }

    @TypeConverter
    fun fromVisibility(level: Visibility?): String? = level?.name

    @TypeConverter
    fun toVisibility(name: String?): Visibility? = name?.let { Visibility.valueOf(it) }

    @TypeConverter
    fun fromDeviceState(state: DeviceState?): String? = state?.name

    @TypeConverter
    fun toDeviceState(name: String?): DeviceState? = name?.let { DeviceState.valueOf(it) }

    @TypeConverter
    fun fromSmartDeviceType(type: SmartDeviceType?): String? = type?.name

    @TypeConverter
    fun toSmartDeviceType(name: String?): SmartDeviceType? = name?.let { SmartDeviceType.valueOf(it) }

    @TypeConverter
    fun fromCalendarProvider(provider: CalendarProvider?): String? = provider?.name

    @TypeConverter
    fun toCalendarProvider(name: String?): CalendarProvider? = name?.let { CalendarProvider.valueOf(it) }

    @TypeConverter
    fun fromCalendarViewType(type: CalendarViewType?): String? = type?.name

    @TypeConverter
    fun toCalendarViewType(name: String?): CalendarViewType? = name?.let { CalendarViewType.valueOf(it) }

    @TypeConverter
    fun fromEncryptionAlgorithm(algo: EncryptionAlgorithm?): String? = algo?.name

    @TypeConverter
    fun toEncryptionAlgorithm(name: String?): EncryptionAlgorithm? = name?.let { EncryptionAlgorithm.valueOf(it) }

    @TypeConverter
    fun fromKeyDerivation(derivation: KeyDerivation?): String? = derivation?.name

    @TypeConverter
    fun toKeyDerivation(name: String?): KeyDerivation? = name?.let { KeyDerivation.valueOf(it) }

    @TypeConverter
    fun fromStorageType(type: StorageType?): String? = type?.name

    @TypeConverter
    fun toStorageType(name: String?): StorageType? = name?.let { StorageType.valueOf(it) }

    @TypeConverter
    fun fromLocationTriggerType(type: LocationTriggerType?): String? = type?.name

    @TypeConverter
    fun toLocationTriggerType(name: String?): LocationTriggerType? = name?.let { LocationTriggerType.valueOf(it) }

    @TypeConverter
    fun fromLifeLogType(type: LifeLogType?): String? = type?.name

    @TypeConverter
    fun toLifeLogType(name: String?): LifeLogType? = name?.let { LifeLogType.valueOf(it) }

    @TypeConverter
    fun fromNotificationPriority(priority: NotificationPriority?): String? = priority?.name

    @TypeConverter
    fun toNotificationPriority(name: String?): NotificationPriority? = name?.let { NotificationPriority.valueOf(it) }

    @TypeConverter
    fun fromPromptCategory(category: PromptCategory?): String? = category?.name

    @TypeConverter
    fun toPromptCategory(name: String?): PromptCategory? = name?.let { PromptCategory.valueOf(it) }

    @TypeConverter
    fun fromRating(rating: Rating?): String? = rating?.name

    @TypeConverter
    fun toRating(name: String?): Rating? = name?.let { Rating.valueOf(it) }

    @TypeConverter
    fun fromReflectionType(type: ReflectionType?): String? = type?.name

    @TypeConverter
    fun toReflectionType(name: String?): ReflectionType? = name?.let { ReflectionType.valueOf(it) }

    @TypeConverter
    fun fromRelationship(relationship: Relationship?): String? = relationship?.name

    @TypeConverter
    fun toRelationship(name: String?): Relationship? = name?.let { Relationship.valueOf(it) }

    @TypeConverter
    fun fromResolutionType(type: ResolutionType?): String? = type?.name

    @TypeConverter
    fun toResolutionType(name: String?): ResolutionType? = name?.let { ResolutionType.valueOf(it) }

    @TypeConverter
    fun fromSafetyEventType(type: SafetyEventType?): String? = type?.name

    @TypeConverter
    fun toSafetyEventType(name: String?): SafetyEventType? = name?.let { SafetyEventType.valueOf(it) }

    @TypeConverter
    fun fromStateOperator(operator: StateOperator?): String? = operator?.name

    @TypeConverter
    fun toStateOperator(name: String?): StateOperator? = name?.let { StateOperator.valueOf(it) }

    @TypeConverter
    fun fromSunEventType(type: SunEventType?): String? = type?.name

    @TypeConverter
    fun toSunEventType(name: String?): SunEventType? = name?.let { SunEventType.valueOf(it) }

    @TypeConverter
    fun fromTripBudget(budget: TripBudget?): String? = budget?.let { gson.toJson(it) }

    @TypeConverter
    fun toTripBudget(json: String?): TripBudget? = json?.let { gson.fromJson(it, TripBudget::class.java) }

    @TypeConverter
    fun fromAutomationConditionEnum(condition: AutomationCondition?): String? = condition?.let { gson.toJson(it) }

    @TypeConverter
    fun toAutomationConditionEnum(json: String?): AutomationCondition? = json?.let { gson.fromJson(it, AutomationCondition::class.java) }

    // ---- ZonedDateTime converters ----
    @TypeConverter
    fun fromZonedDateTime(zdt: ZonedDateTime?): Long? = zdt?.toInstant()?.toEpochMilli()

    @TypeConverter
    fun toZonedDateTime(epochMilli: Long?): ZonedDateTime? = epochMilli?.let {
        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())
    }

    // ---- Duration converters ----
    @TypeConverter
    fun fromDuration(duration: Duration?): Long? = duration?.toMillis()

    @TypeConverter
    fun toDuration(millis: Long?): Duration? = millis?.let { Duration.ofMillis(it) }

    // ---- LocalTime converters ----
    @TypeConverter
    fun fromLocalTime2(time: LocalTime?): Long? = time?.toSecondOfDay()?.toLong()

    @TypeConverter
    fun toLocalTime2(seconds: Long?): LocalTime? = seconds?.let { LocalTime.ofSecondOfDay(it) }

    // ---- IntRange converters ----
    @TypeConverter
    fun fromIntRange(range: IntRange?): String? = range?.let { "${it.first}..${it.last}" }

    @TypeConverter
    fun toIntRange(str: String?): IntRange? = str?.let {
        val parts = it.split("..")
        if (parts.size == 2) IntRange(parts[0].toInt(), parts[1].toInt()) else null
    }

    // ---- Set<String> converters (via Gson) ----
    @TypeConverter
    fun fromStringSet2(set: Set<String>?): String? = set?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringSet2(json: String?): Set<String>? = json?.let {
        val type = object : TypeToken<Set<String>>() {}.type
        gson.fromJson(it, type)
    }

    // ---- Generic complex object converters via Gson ----
    @TypeConverter
    fun fromBackupSchedule(obj: BackupSchedule?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toBackupSchedule(json: String?): BackupSchedule? = json?.let { gson.fromJson(it, BackupSchedule::class.java) }

    @TypeConverter
    fun fromEncryptionConfig(obj: EncryptionConfig?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toEncryptionConfig(json: String?): EncryptionConfig? = json?.let { gson.fromJson(it, EncryptionConfig::class.java) }

    @TypeConverter
    fun fromStorageConfig(obj: StorageConfig?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toStorageConfig(json: String?): StorageConfig? = json?.let { gson.fromJson(it, StorageConfig::class.java) }

    @TypeConverter
    fun fromBackupIncludes(obj: BackupIncludes?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toBackupIncludes(json: String?): BackupIncludes? = json?.let { gson.fromJson(it, BackupIncludes::class.java) }

    @TypeConverter
    fun fromRetentionPolicy(obj: RetentionPolicy?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toRetentionPolicy(json: String?): RetentionPolicy? = json?.let { gson.fromJson(it, RetentionPolicy::class.java) }

    @TypeConverter
    fun fromBackupManifest(obj: BackupManifest?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toBackupManifest(json: String?): BackupManifest? = json?.let { gson.fromJson(it, BackupManifest::class.java) }

    @TypeConverter
    fun fromListManifestFile(list: List<ManifestFile>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListManifestFile(json: String?): List<ManifestFile>? = json?.let {
        val type = object : TypeToken<List<ManifestFile>>() {}.type
        gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromHabitReminder(obj: HabitReminder?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toHabitReminder(json: String?): HabitReminder? = json?.let { gson.fromJson(it, HabitReminder::class.java) }

    @TypeConverter
    fun fromHabitStreak(obj: HabitStreak?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toHabitStreak(json: String?): HabitStreak? = json?.let { gson.fromJson(it, HabitStreak::class.java) }

    @TypeConverter
    fun fromDeckOptions(obj: DeckOptions?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toDeckOptions(json: String?): DeckOptions? = json?.let { gson.fromJson(it, DeckOptions::class.java) }

    @TypeConverter
    fun fromNutrients(obj: Nutrients?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toNutrients(json: String?): Nutrients? = json?.let { gson.fromJson(it, Nutrients::class.java) }

    @TypeConverter
    fun fromMealDistribution(obj: MealDistribution?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toMealDistribution(json: String?): MealDistribution? = json?.let { gson.fromJson(it, MealDistribution::class.java) }

    @TypeConverter
    fun fromBackgroundTrack(obj: BackgroundTrack?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toBackgroundTrack(json: String?): BackgroundTrack? = json?.let { gson.fromJson(it, BackgroundTrack::class.java) }

    @TypeConverter
    fun fromBreathingPattern(obj: BreathingPattern?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toBreathingPattern(json: String?): BreathingPattern? = json?.let { gson.fromJson(it, BreathingPattern::class.java) }

    @TypeConverter
    fun fromResolution(obj: Resolution?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toResolution(json: String?): Resolution? = json?.let { gson.fromJson(it, Resolution::class.java) }

    @TypeConverter
    fun fromScoreFactors(obj: ScoreFactors?): String? = obj?.let { gson.toJson(it) }
    @TypeConverter
    fun toScoreFactors(json: String?): ScoreFactors? = json?.let { gson.fromJson(it, ScoreFactors::class.java) }

    // ---- List<T> converters via Gson ----
    @TypeConverter
    fun fromListContactAddress(list: List<ContactAddress>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListContactAddress(json: String?): List<ContactAddress>? = json?.let {
        val type = object : TypeToken<List<ContactAddress>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListContactEmail(list: List<ContactEmail>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListContactEmail(json: String?): List<ContactEmail>? = json?.let {
        val type = object : TypeToken<List<ContactEmail>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListContactPhone(list: List<ContactPhone>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListContactPhone(json: String?): List<ContactPhone>? = json?.let {
        val type = object : TypeToken<List<ContactPhone>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListSafetyContact(list: List<SafetyContact>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListSafetyContact(json: String?): List<SafetyContact>? = json?.let {
        val type = object : TypeToken<List<SafetyContact>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListSceneDeviceState(list: List<SceneDeviceState>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListSceneDeviceState(json: String?): List<SceneDeviceState>? = json?.let {
        val type = object : TypeToken<List<SceneDeviceState>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListHomeAutomationAction(list: List<HomeAutomationAction>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListHomeAutomationAction(json: String?): List<HomeAutomationAction>? = json?.let {
        val type = object : TypeToken<List<HomeAutomationAction>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListAutomationCondition2(list: List<AutomationCondition>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListAutomationCondition2(json: String?): List<AutomationCondition>? = json?.let {
        val type = object : TypeToken<List<AutomationCondition>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListHomeAutomationTrigger(list: List<HomeAutomationTrigger>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListHomeAutomationTrigger(json: String?): List<HomeAutomationTrigger>? = json?.let {
        val type = object : TypeToken<List<HomeAutomationTrigger>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListMealFoodItem(list: List<MealFoodItem>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListMealFoodItem(json: String?): List<MealFoodItem>? = json?.let {
        val type = object : TypeToken<List<MealFoodItem>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListPackingItem(list: List<PackingItem>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListPackingItem(json: String?): List<PackingItem>? = json?.let {
        val type = object : TypeToken<List<PackingItem>>() {}.type; gson.fromJson(it, type)
    }

    @TypeConverter
    fun fromListRecipeIngredient(list: List<RecipeIngredient>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toListRecipeIngredient(json: String?): List<RecipeIngredient>? = json?.let {
        val type = object : TypeToken<List<RecipeIngredient>>() {}.type; gson.fromJson(it, type)
    }

    // ---- Set<MealType> via Gson ----
    @TypeConverter
    fun fromSetMealType(set: Set<MealType>?): String? = set?.let { gson.toJson(it) }
    @TypeConverter
    fun toSetMealType(json: String?): Set<MealType>? = json?.let {
        val type = object : TypeToken<Set<MealType>>() {}.type; gson.fromJson(it, type)
    }

    // ---- Map<String, Int> via Gson ----
    @TypeConverter
    fun fromMapStringInt(map: Map<String, Int>?): String? = map?.let { gson.toJson(it) }
    @TypeConverter
    fun toMapStringInt(json: String?): Map<String, Int>? = json?.let {
        val type = object : TypeToken<Map<String, Int>>() {}.type; gson.fromJson(it, type)
    }

    // ---- Set<DayOfWeek> via Gson ----
    @TypeConverter
    fun fromDayOfWeekSet2(set: Set<DayOfWeek>?): String? = set?.let { gson.toJson(it) }
    @TypeConverter
    fun toDayOfWeekSet2(json: String?): Set<DayOfWeek>? = json?.let {
        val type = object : TypeToken<Set<DayOfWeek>>() {}.type; gson.fromJson(it, type)
    }

    // ---- List<DayOfWeek> via Gson ----
    @TypeConverter
    fun fromDayOfWeekList(list: List<DayOfWeek>?): String? = list?.let { gson.toJson(it) }
    @TypeConverter
    fun toDayOfWeekList(json: String?): List<DayOfWeek>? = json?.let {
        val type = object : TypeToken<List<DayOfWeek>>() {}.type; gson.fromJson(it, type)
    }

    // ---- List<Int> already exists, but add Set<Int> ----
    @TypeConverter
    fun fromIntSet(set: Set<Int>?): String? = set?.let { gson.toJson(it) }
    @TypeConverter
    fun toIntSet(json: String?): Set<Int>? = json?.let {
        val type = object : TypeToken<Set<Int>>() {}.type; gson.fromJson(it, type)
    }

    // ---- Map<String, Any> via Gson ----
    @TypeConverter
    fun fromMapStringAny(map: Map<String, Any>?): String? = map?.let { gson.toJson(it) }
    @TypeConverter
    fun toMapStringAny(json: String?): Map<String, Any>? = json?.let {
        val type = object : TypeToken<Map<String, Any>>() {}.type; gson.fromJson(it, type)
    }
}
