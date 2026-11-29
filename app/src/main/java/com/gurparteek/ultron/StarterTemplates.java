package com.gurparteek.ultron;

final class StarterTemplates {
    private StarterTemplates() {}

    static String create(String type, String idea) {
        if ("app".equals(type)) {
            return "App starter plan\n\nIdea: " + idea + "\n\n1. Define the main user journey.\n2. Create screens: Home, Create, Preview, Settings.\n3. Add sign-in and a secure server endpoint for AI requests.\n4. Build and test an installable Android release.\n\nUltron generated a product outline. A backend is required to safely use AI APIs.";
        }
        return "Website starter\n\nIdea: " + idea + "\n\nSuggested sections:\n• Hero with a clear call to action\n• Services or features\n• Social proof\n• Contact / booking form\n\nStarter HTML:\n<!doctype html>\n<html><head><title>Your site</title></head><body>\n  <main><h1>Your business</h1><p>Welcome.</p><button>Contact us</button></main>\n</body></html>\n\nConnect a secure AI backend to turn this outline into tailored, multi-file code.";
    }
}
