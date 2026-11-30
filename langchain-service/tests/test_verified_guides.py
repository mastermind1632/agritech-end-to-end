"""Curated guides answer with their own sentences, never with another topic."""
import unittest

from app.verified_guides import guide_reply

PLANTING = {"id": "guide:planting", "title": "Planting calendar", "content": (
    "Planting time depends on frost, rainfall, altitude and the variety, so confirm with the seed packet. "
    "In frost-free areas of Limpopo, tomatoes are mainly grown as a winter crop: transplant from about February to April. "
    "Maize is planted in the summer rainfall season, usually October to December. "
    "Onions are usually sown from about February to April.")}
SOIL = {"id": "guide:soil", "title": "Soil health", "content": (
    "Test the soil every two to three years. "
    "Most vegetables grow best at a soil pH of about 6 to 7; acid soils are corrected with agricultural lime. "
    "Add compost to improve soil structure.")}
WATER = {"id": "guide:water", "title": "Water", "content": "Check soil moisture before watering."}


class VerifiedGuideTests(unittest.TestCase):
    def test_answers_with_matching_sentences_only(self):
        answer = guide_reply("When should I plant tomatoes in Limpopo?", [PLANTING])
        self.assertIn("February to April", answer)
        self.assertIn("confirm with the seed packet", answer)
        self.assertNotIn("Maize", answer)

    def test_stemming_matches_acidic_to_acid(self):
        answer = guide_reply("How do I fix acidic soil?", [SOIL, PLANTING])
        self.assertIn("agricultural lime", answer)
        self.assertNotIn("tomatoes", answer)

    def test_other_guides_and_unmatched_questions_use_the_model(self):
        self.assertIsNone(guide_reply("How often should I water?", [WATER]))
        self.assertIsNone(guide_reply("zzz qqq", [PLANTING]))
        self.assertIsNone(guide_reply("anything", []))


if __name__ == "__main__":
    unittest.main()
