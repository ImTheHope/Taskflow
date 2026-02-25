package com.taskflow.i18n;

/**
 * French translations for all user-facing messages.
 */
public class MessagesFR implements Messages {

    @Override public String bannerTagline() { return "Vos taches, sous controle."; }

    @Override public String statusTodo() { return "[A FAIRE]"; }
    @Override public String statusInProgress() { return "[EN COURS]"; }
    @Override public String statusDone() { return "[TERMINE]"; }

    @Override public String priorityLow() { return "Basse"; }
    @Override public String priorityMedium() { return "Moyenne"; }
    @Override public String priorityHigh() { return "Haute"; }

    @Override public String actionCreated() { return "Cree"; }
    @Override public String actionUpdated() { return "Modifie"; }
    @Override public String actionMarkedDone() { return "Marque comme termine"; }
    @Override public String actionMarkedInProgress() { return "Marque comme en cours"; }
    @Override public String actionDeleted() { return "Tache supprimee."; }
    @Override public String actionCancelled() { return "Suppression annulee."; }

    @Override public String confirmDelete() { return "Etes-vous sur ? (o/n) : "; }
    @Override public String chooseLanguage() { return "Choose language / Choisir la langue (en/fr) : "; }

    @Override public String errorUnknownCommand(String cmd) { return "Commande inconnue : " + cmd + ". Tapez 'help' pour voir les commandes."; }
    @Override public String errorUsageAdd() { return "Usage : add <titre> [-d description] [-p low|medium|high]"; }
    @Override public String errorUsageDone() { return "Usage : done <id>"; }
    @Override public String errorUsageProgress() { return "Usage : progress <id>"; }
    @Override public String errorUsageEdit() { return "Usage : edit <id> [-t titre] [-d description] [-p low|medium|high]"; }
    @Override public String errorUsageDelete() { return "Usage : delete <id>"; }
    @Override public String errorInvalidPriority(String v) { return "Priorite invalide : " + v + ". Utilisez : low, medium, high"; }
    @Override public String errorInvalidStatus(String v) { return "Statut invalide : " + v + ". Utilisez : todo, inprogress, done"; }

    @Override public String noTasksFound() { return "Aucune tache trouvee."; }
    @Override public String headerID() { return "ID"; }
    @Override public String headerTitle() { return "TITRE"; }
    @Override public String headerStatus() { return "STATUT"; }
    @Override public String headerPriority() { return "PRIORITE"; }
    @Override public String headerCreated() { return "CREE LE"; }
    @Override public String tipShortIds() { return "Astuce : vous pouvez utiliser les 4-5 premiers caracteres de l'ID."; }

    @Override public String statsTitle() { return "Statistiques"; }
    @Override public String statsTotal() { return "Total"; }
    @Override public String statsTodo() { return "A faire"; }
    @Override public String statsInProgress() { return "En cours"; }
    @Override public String statsDone() { return "Termine"; }
    @Override public String statsCompletion() { return "Progression"; }

    @Override public String helpTitle() { return "Commandes disponibles :"; }
    @Override public String helpAdd() { return "Ajouter une tache"; }
    @Override public String helpList() { return "Lister les taches avec filtres"; }
    @Override public String helpDone() { return "Marquer comme termine"; }
    @Override public String helpProgress() { return "Marquer comme en cours"; }
    @Override public String helpEdit() { return "Modifier une tache"; }
    @Override public String helpDelete() { return "Supprimer une tache"; }
    @Override public String helpStats() { return "Afficher les statistiques"; }
    @Override public String helpHelp() { return "Afficher cette aide"; }
    @Override public String helpExit() { return "Quitter TaskFlow"; }

    @Override public String goodbye() { return "Au revoir !"; }
}
