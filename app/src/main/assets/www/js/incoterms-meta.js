/* TL Incoterms Pro v19 — Métadonnées & Précisions ICC Incoterms® 2020 */
(function (global) {
  'use strict';

  global.TL_VERSION = '19.0.0';
  global.TL_ICC_NOTES = {
    source: 'ICC Incoterms® 2020 (Chambre de commerce internationale, publication n° 723)',
    disclaimer: 'Les grilles simplifiées par colonnes facilitent la révision BTS TL. En situation contractuelle réelle, se référer aux règles officielles A1–A10 / B1–B10 de l’ICC.',
    nuances: {
      FCA: 'Deux lieux de livraison possibles : locaux du vendeur (chargé sur le véhicule de l’acheteur, sans pré-acheminement) ou lieu nommé/terminal (non déchargé du véhicule du vendeur). Option B/L avec mention « à bord » introduite en 2020.',
      CIP: 'Couverture d’assurance obligatoire ICC Clause (A) tous risques (110 % de la valeur CIP), contrairement à CIF qui exige ICC Clause (C) minimale.',
      CIF: 'Strictement maritime/fluvial. Assurance minimale ICC Clause (C) (110 % de la valeur CIF). Risque transféré à bord au port d’embarquement.',
      CPT: 'Dissociation coût/risque : le vendeur paie le fret jusqu’à destination, mais le risque est transféré dès la remise au premier transporteur.',
      DPU: 'Seule règle Incoterms® 2020 imposant au vendeur le déchargement à destination (remplace l’ancien DAT 2010).',
      DDP: 'Obligation maximale du vendeur (droits/taxes import inclus). Le déchargement final chez l’acheteur reste exclu sauf clause expresse.'
    }
  };
})(typeof window !== 'undefined' ? window : globalThis);
