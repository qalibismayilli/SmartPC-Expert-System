# SmartPC – Computer Troubleshooting Expert System

A small rule-based Expert System that suggests possible computer problems from a list of symptoms.
It was built as a demo for an Artificial Intelligence course. It uses no Machine Learning.

## Technologies

Java 21, Spring Boot 3, Spring Web, Maven, JUnit 5

## Expert System Concepts

An Expert System imitates how a specialist reasons, using knowledge that people wrote down explicitly.
This one keeps the **knowledge** (what is known about computers) separate from the **reasoning**
(how that knowledge is applied).

### Knowledge Base

`KnowledgeBase.java` holds 15 rules in a Java list. Each rule has an ID, required symptoms,
diagnosis, severity, explanation, possible causes and recommended troubleshooting steps.

### IF-THEN Rules

The required symptoms are the IF part (joined by AND); the diagnosis is the THEN part.

```text
IF BLUE_SCREEN AND UNEXPECTED_RESTART
THEN "Possible blue screen (system crash) error" (R013, HIGH)
```

| Rule | IF (all symptoms) | THEN | Severity |
|------|-------------------|------|----------|
| R001 | `COMPUTER_NOT_TURNING_ON`, `POWER_INDICATOR_OFF`, `NO_FAN_NOISE` | Possible power supply issue | HIGH |
| R002 | `BLACK_SCREEN`, `POWER_INDICATOR_ON` | Possible display or graphics issue | HIGH |
| R003 | `COMPUTER_HOT`, `LOUD_FAN_NOISE` | Possible overheating issue | HIGH |
| R004 | `SLOW_PERFORMANCE`, `PROGRAMS_OPEN_SLOWLY` | Possible slow performance issue | MEDIUM |
| R005 | `NO_INTERNET_ACCESS`, `NETWORK_WARNING_ICON` | Possible internet connectivity issue | MEDIUM |
| R006 | `UNEXPECTED_SHUTDOWN`, `COMPUTER_HOT` | Possible unexpected shutdown due to overheating | HIGH |
| R007 | `SLOW_PERFORMANCE`, `DISK_CLICKING_NOISE`, `FILE_ERRORS` | Possible hard disk problem | HIGH |
| R008 | `BATTERY_NOT_CHARGING`, `CHARGER_CONNECTED` | Possible battery charging problem | MEDIUM |
| R009 | `BLACK_SCREEN`, `BEEP_CODES_AT_STARTUP` | Possible RAM issue | HIGH |
| R010 | `HIGH_CPU_USAGE`, `SYSTEM_FREEZES` | Possible CPU overload or processor issue | MEDIUM |
| R011 | `DEVICE_NOT_WORKING`, `RECENT_DRIVER_UPDATE` | Possible driver conflict | MEDIUM |
| R012 | `WINDOWS_NOT_BOOTING`, `BOOT_ERROR_MESSAGE` | Possible Windows boot failure | HIGH |
| R013 | `BLUE_SCREEN`, `UNEXPECTED_RESTART` | Possible blue screen (system crash) error | HIGH |
| R014 | `USB_DEVICE_NOT_DETECTED`, `DEVICE_NOT_WORKING` | Possible peripheral device problem | MEDIUM |
| R015 | `NO_SOUND`, `SPEAKERS_CONNECTED` | Possible audio configuration problem | LOW |

### Inference Engine

`InferenceEngine.java` applies data-driven **Forward Chaining**:

1. The reported symptoms become the known facts (case and surrounding spaces are ignored).
2. Every rule whose required symptoms are all among the facts fires.
3. Matches are ordered by number of required symptoms, then severity (HIGH, MEDIUM, LOW),
   then Knowledge Base order. No probabilities or scores are used.
4. If no rule fires, the response says the symptoms are insufficient, lists unrecognised ones and
   shows what up to 3 partially matched rules are still missing.

No rule's conclusion is a condition of another rule, so the chain is one step long and a single
pass over the rules is enough.

### Reading a Response

- `confirmedSymptoms`: facts you reported that support the result.
- `possibleCauses`: hypotheses that still need to be checked. The system has not verified them.
- `explanation`: why the rule fired.
- `recommendations`: troubleshooting steps.
- `otherMatches`: other rules that also fired (omitted when there are none).

## How to Run

Requires JDK 21 and Maven.

```bash
mvn test              # run the tests
mvn spring-boot:run   # start on http://localhost:8080
```

## API Examples

### POST /api/diagnosis

```bash
curl -X POST http://localhost:8080/api/diagnosis \
  -H "Content-Type: application/json" \
  -d '{"symptoms":["COMPUTER_NOT_TURNING_ON","POWER_INDICATOR_OFF","NO_FAN_NOISE"]}'
```

```json
{
  "diagnosis": "Possible power supply issue",
  "severity": "HIGH",
  "matchedRule": "R001",
  "explanation": "The provided symptoms indicate a possible power supply problem. Rule R001 matched because all of its required symptoms were reported: COMPUTER_NOT_TURNING_ON, POWER_INDICATOR_OFF, NO_FAN_NOISE.",
  "confirmedSymptoms": ["COMPUTER_NOT_TURNING_ON", "POWER_INDICATOR_OFF", "NO_FAN_NOISE"],
  "possibleCauses": ["Faulty power cable or outlet.", "Failed power adapter or power supply unit."],
  "recommendations": ["Check the power cable.", "Check the power outlet.", "Inspect the power adapter."]
}
```

If the symptoms are insufficient, for example `{"symptoms":["BLUE_SCREEN"]}`:

```json
{
  "diagnosis": "No matching diagnosis found",
  "severity": null,
  "matchedRule": null,
  "explanation": "The symptoms are insufficient for a diagnosis: no rule has all of its conditions met.",
  "confirmedSymptoms": ["BLUE_SCREEN"],
  "possibleCauses": [],
  "recommendations": ["For 'Possible blue screen (system crash) error', also check for: UNEXPECTED_RESTART"]
}
```

### GET /api/rules

```bash
curl http://localhost:8080/api/rules
```

Returns all 15 rules. First item:

```json
{
  "id": "R001",
  "requiredSymptoms": ["COMPUTER_NOT_TURNING_ON", "POWER_INDICATOR_OFF", "NO_FAN_NOISE"],
  "diagnosis": "Possible power supply issue",
  "severity": "HIGH",
  "explanation": "The provided symptoms indicate a possible power supply problem.",
  "possibleCauses": ["Faulty power cable or outlet.", "Failed power adapter or power supply unit."],
  "recommendations": ["Check the power cable.", "Check the power outlet.", "Inspect the power adapter."]
}
```
