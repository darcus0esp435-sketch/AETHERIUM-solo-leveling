# Parche: comandos jugador + puente Solo Leveling

Solo lo NUEVO de esta entrega.

## Contenido
- `java/commands/AMLCommand.java` → reemplaza el comando
- `java/api/events/MobKilledByPlayerEvent.java` → evento nuevo
- `java/listeners/CombatListener.java` → dispara logros + evento puente
- `plugin.yml` → permisos stats/top/achievements
- snippets de leaderboard en AchievementManager y API

## Comandos
- `/aml stats [jugador]`
- `/aml top [damage|kills]`
- `/aml achievements`

## Solo Leveling
Escucha `com.aetherium.moblevels.api.events.MobKilledByPlayerEvent`
y usa `getEffectiveXpMultiplier()`, `getMobLevel()`, `getMobRank()`.
