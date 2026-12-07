package com.enset.expedition.observateurs;

import com.enset.expedition.model.Expedition;

public interface ObservateurExpedition {
    void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat);
}