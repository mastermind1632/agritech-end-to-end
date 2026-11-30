"""Questions without verified sources get a helpful reply instead of a dead end."""
import unittest

from app.workflow import HELP_TEXT, Workflow


def reply(question, policy_reply=None):
    return Workflow.policy(None, {"question": question, "policy_reply": policy_reply}, None)


class PolicyReplyTests(unittest.TestCase):
    def test_greetings_are_welcomed_with_examples(self):
        for greeting in ("hello", "Hi!", "Good morning", "Dumela", "hey there"):
            result = reply(greeting)
            self.assertTrue(result["answer"].startswith("Hello!"), greeting)
            self.assertIn(HELP_TEXT, result["answer"])
            self.assertEqual(result["route"], "policy")

    def test_thanks_and_help_requests(self):
        self.assertIn("You're welcome", reply("thank you")["answer"])
        self.assertEqual(reply("What can you do?")["answer"], HELP_TEXT)

    def test_unknown_topics_do_not_guess(self):
        answer = reply("Who won the football yesterday?")["answer"]
        self.assertIn("won't guess", answer)
        self.assertIn(HELP_TEXT, answer)

    def test_backend_policy_reply_still_wins(self):
        self.assertEqual(reply("hello", "Only farming questions are supported.")["answer"],
                         "Only farming questions are supported.")


if __name__ == "__main__":
    unittest.main()
