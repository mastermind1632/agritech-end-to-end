package tut.ac.za.AgriFinanceAPIs.ai;

import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class FarmKnowledgeService {
    record Snippet(String id, String title, String content) {}

    private static final List<Snippet> GUIDES = List.of(
            new Snippet("guide:seed", "Crop seeds", "Crop seeds are agricultural planting seeds. Marketplace contains supplier product listings and listed prices; catalogue listings do not prove stock availability. Agricultural supply shops, farmers' cooperatives and nurseries are general places to check, not verified local suppliers. Seed variety suitability depends on crop, local climate, water and planting season. Packet variety, germination information and expiry date help compare seeds. Pack size and delivery costs affect comparisons."),
            new Snippet("guide:fertiliser", "Fertiliser budgeting", "Fertiliser (fertilizer) spending can be compared in the ledger and Marketplace catalogue. Compare equivalent nutrient content and pack sizes, including transport. Use a soil test and local agricultural advice before choosing nutrient rates. Do not guess application rates or promise yields. Group buying can offer savings only when the actual order terms confirm a discount."),
            new Snippet("guide:ledger", "Farm ledger and budgeting", "My Finances records sales/income and expenses, with amounts, dates and expense categories. Profit is sales minus expenses, not the bank balance. Record seed, fertiliser, transport and labour costs. Use only the current farmer's supplied figures; missing records are unknown, not zero. An AI reply cannot create or modify a ledger entry."),
            new Snippet("guide:buying", "Suppliers and group buying", "Marketplace lists product names and listed prices. Group Orders pools orders for supplier products. An open order has a target quantity, current quantity and discount rate. Check product, quantity, delivery and final price before joining. Do not invent stock, delivery dates or discounts, or claim an order has been placed."),
            new Snippet("guide:water", "Water and irrigation", "Check soil moisture before watering. Apply water to the soil around the roots and allow it to soak in rather than pooling. Avoid keeping the soil waterlogged. Check irrigation leaks. Exact amounts and schedules depend on crop, growth stage, soil, rainfall, location and available water; there is no universal watering schedule."),
            new Snippet("guide:rotation", "Crop rotation", "Crop rotation alternates crop families across seasons. It can help manage soil fertility and pest pressure. Ask about the previous crop, next crop, location and water before suggesting a rotation. No guaranteed yield or profit can be inferred from rotation alone."),
            new Snippet("guide:analytics", "Farmer clusters, nearest matches and anomalies", "K-means clustering groups farmers by spending, orders and product behaviour. Nearest matching finds similar farmer profiles; similarity is not a credit score or proof of eligibility. Anomalies flag unusual spending or order signals for review, not confirmed fraud. Actual analytics results are needed to establish cluster membership."),
            new Snippet("guide:produce", "Produce markets and buyers", "Produce Markets matches recorded buyer requests to the farmer's production profile using crop, harvest month, delivery radius and capacity. Production profiles contain farm size, crop, province, district, private coordinates, planting and harvest months, capacity and consent settings. No matching request means no buyer opportunity is currently recorded. Listings and Demand insights show recorded produce supply and demand, not confirmed sales. Marketplace and Group Orders cover farm inputs such as seeds, not harvest buyer requests."),
            new Snippet("guide:pests", "Pests and diseases (integrated pest management)", "Scout crops at least once a week and check the undersides of leaves, new growth and fruit. Identify the pest or disease before treating it; a local extension officer or the Agricultural Research Council (ARC) can help with identification. Aphids are small soft-bodied insects that cluster on new growth and under leaves of crops such as cabbage, spinach and tomatoes. Control aphids and similar insects (whitefly, red spider mite, bollworm, cutworm) by encouraging natural enemies such as ladybirds, lacewings and parasitic wasps, removing badly infested leaves or plants, washing small colonies off with a strong water spray, controlling weeds that host pests, and using insecticidal soap or another product registered for that crop and pest. In South Africa, use only agricultural remedies registered under Act 36 of 1947, follow the label rate, wear protective clothing, rotate chemical groups to slow resistance and keep to the withholding period before harvest. For leaf diseases such as early or late blight on tomatoes, remove infected leaves, avoid wetting leaves when watering, space plants for air flow and rotate crops."),
            new Snippet("guide:planting", "Planting calendar (Limpopo and South Africa)", "Planting time depends on frost, rainfall, altitude and the variety, so confirm with the seed packet and a local extension officer. In frost-free areas of Limpopo such as the lowveld around Tzaneen, tomatoes are mainly grown as a winter crop: sow in seedbeds or buy seedlings and transplant from about February to April, with spring plantings from about August where summer heat, rain and disease allow. In areas with frost (highveld), plant tomatoes after the last frost, from about September to January. Cabbage is a cool-season crop: in the lowveld transplant from about February to May; in frost areas it can be planted in late summer and autumn. Maize is planted in the summer rainfall season, usually October to December after the first good rains. Butternut and other pumpkins grow in the warm season, from about August to January in frost-free areas. Spinach (Swiss chard) grows most of the year in mild areas, best from February to August. Onions (short-day types) are usually sown from about February to April. Avocado trees are best planted in spring or early summer (about September to November) with irrigation available. Seedlings should be hardened off before transplanting."),
            new Snippet("guide:compliance", "Business registration, tax and VAT", "Business Builder gives each farmer a personalised checklist and compliance calendar. A farm business can register a company or co-operative with CIPC (online through BizPortal). Register for income tax with SARS. VAT registration is compulsory when taxable supplies exceed the SARS threshold in any 12-month period (R1 million, the value Business Builder uses; check SARS for the current amount because it can be changed in the national budget). A business may register voluntarily once taxable supplies exceed R50 000. Many fresh fruit and vegetables are zero-rated for VAT, but a VAT-registered farmer must still issue tax invoices and submit VAT returns. Employers must register for UIF with the Department of Employment and Labour, for COIDA (Compensation Fund) when they employ workers, and for PAYE with SARS when salaries are above the tax threshold. Keep records of income, expenses and invoices for at least five years. Confirm details with SARS, CIPC or a registered tax practitioner because rules and thresholds can change."),
            new Snippet("guide:soil", "Soil health and fertility", "Test the soil every two to three years, before planting a new crop, through an accredited soil laboratory or the ARC. A soil test shows pH, nutrients and organic matter. Most vegetables grow best at a soil pH of about 6 to 7; acid soils are corrected with agricultural lime according to the soil test, applied well before planting. Add compost or well-rotted manure to improve soil structure and water holding. Keep the soil covered with mulch or cover crops to reduce erosion and moisture loss, and rotate crop families. Fertiliser rates should follow the soil test and the crop's needs, not a guess."));

    // Tokenize conversational filler with the same configuration so show/shows/showing cannot
    // retrieve a farming document without a matching subject. Already-stemmed query lexemes use
    // the simple parser to avoid stemming them twice (for example, fertilis -> fertili).
    private static final String SEARCH = """
            WITH search AS (
                SELECT to_tsquery('simple', coalesce(string_agg(quote_literal(term), ' | '), '')) AS query
                FROM unnest(tsvector_to_array(to_tsvector('english', ?))) AS terms(term)
                WHERE term <> ALL(tsvector_to_array(to_tsvector('english',
                    'ask check create describe explain find get give help information know look make need please provide say show suggest tell use want write advice')))
            ), documents(id, title, content) AS (%s), indexed AS (
                SELECT *, to_tsvector('english', %s) AS terms FROM documents
            )
            SELECT id, title, content FROM indexed, search
            WHERE terms @@ search.query
            ORDER BY ts_rank_cd(terms, search.query) DESC, id
            LIMIT ?
            """;

    private static final java.util.Properties EXTERNAL = loadSources();
    private final JdbcTemplate jdbc;

    private static java.util.Properties loadSources() {
        java.util.Properties sources = new java.util.Properties();
        try (var input = FarmKnowledgeService.class.getResourceAsStream("/knowledge/farming.properties")) {
            if (input == null) throw new IllegalStateException("Farming knowledge resource is missing");
            sources.load(new java.io.InputStreamReader(input, java.nio.charset.StandardCharsets.UTF_8));
            return sources;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot load farming knowledge", e);
        }
    }

    static List<Snippet> guides() {
        List<Snippet> guides = new ArrayList<>(GUIDES);
        for (String id : EXTERNAL.getProperty("ids").split(",")) {
            guides.add(new Snippet("source:" + id, EXTERNAL.getProperty(id + ".title"),
                    EXTERNAL.getProperty(id + ".content") + "\nRegion: " + EXTERNAL.getProperty(id + ".region")
                    + "\nSource checked: " + EXTERNAL.getProperty(id + ".checkedOn")
                    + ". Editorial summary; agronomist review pending."));
        }
        return List.copyOf(guides);
    }

    static ChatResponse.Source citation(Snippet snippet) {
        if (!snippet.id().startsWith("source:"))
            return new ChatResponse.Source(snippet.id(), snippet.title(), null, "AgriTech",
                    "South Africa / AgriTech app", null, snippet.id().startsWith("product:")
                            ? "Live catalogue listing; stock unverified" : "AgriTech app guidance");
        String id = snippet.id().substring(7);
        return new ChatResponse.Source(snippet.id(), snippet.title(), EXTERNAL.getProperty(id + ".url"),
                EXTERNAL.getProperty(id + ".publisher"), EXTERNAL.getProperty(id + ".region"),
                EXTERNAL.getProperty(id + ".checkedOn"),
                "Editorial source summary; agronomist review pending. Publication date: "
                        + EXTERNAL.getProperty(id + ".publicationDate"));
    }

    public FarmKnowledgeService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Snippet> retrieve(String question) {
        List<Object> guideArgs = new ArrayList<>();
        guideArgs.add(question);
        List<Snippet> guides = guides();
        for (Snippet guide : guides) {
            guideArgs.add(guide.id());
            guideArgs.add(guide.title());
            guideArgs.add(guide.content());
        }
        guideArgs.add(3);
        String values = "VALUES " + String.join(",", java.util.Collections.nCopies(guides.size(), "(?::text, ?::text, ?::text)"));
        List<Snippet> snippets = new ArrayList<>(query(SEARCH.formatted(values,
                "title || ' ' || content"), guideArgs.toArray()));
        // Retrieve only public catalogue/order facts, never farmer accounts or other farmers' ledgers.
        String catalogue = """
                SELECT 'product:' || p.id::text, p.product_name::text,
                       json_build_object('productName', p.product_name, 'supplierName', s.name,
                           'listedPriceZar', p.price, 'openGroupOrders', coalesce((SELECT json_agg(
                               json_build_object('orderId', g.id, 'targetQuantity', g.target_quantity,
                                   'currentQuantity', g.current_quantity, 'discountPercent', coalesce(g.discount_rate, 0))
                               ORDER BY g.id) FROM group_orders g
                               WHERE g.product_id = p.id AND g.status = 'open'), '[]'::json))::text
                FROM supplier_products p JOIN suppliers s ON s.id = p.supplier_id
                """;
        snippets.addAll(query(SEARCH.formatted(catalogue, "title"), question, 3));
        return List.copyOf(snippets);
    }

    private List<Snippet> query(String sql, Object... args) {
        return jdbc.query(sql, (row, index) -> new Snippet(row.getString("id"),
                row.getString("title"), row.getString("content")), args);
    }
}
