package com.example.data

data class TrainingStep(
    val id: String,
    val title: String,
    val instruction: String,
    val vetTip: String
)

data class TrainingChapter(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val difficulty: String, // "Easy", "Medium", "Advanced"
    val duration: String, // e.g., "1-2 Weeks"
    val vetQuote: String, // Dr. Emily's specialized advice
    val steps: List<TrainingStep>,
    val graphicType: String // "litter", "clicker", "scratch", "social", "leash"
)

object TrainingData {
    val chapters = listOf(
        TrainingChapter(
            id = "litter",
            title = "Litter Box Mastery",
            subtitle = "Zero accidents guide for kittens and adult cats",
            description = "Felines are naturally clean creatures. Litter training utilizes their natural instinct to burry and cover their elimination. This guide ensures a clean, scent-free, and stress-free process.",
            difficulty = "Easy",
            duration = "3-5 Days",
            vetQuote = "Dr. Mitun Sarkar says: 'Never punish a cat for accidents. Punishment breeds fear and makes them hide their accidents. Instead, ensure the litter box is clean and in a low-traffic location.'",
            graphicType = "litter",
            steps = listOf(
                TrainingStep(
                    id = "litter_1",
                    title = "Choose the Right Equipment",
                    instruction = "Retrieve an open-top plastic litter box. For kittens, use low-sided boxes so they can climb in easily. Use unscented clumping clay or pine litter.",
                    vetTip = "Avoid perfumed litters. Feline noses are extremely sensitive, and heavy floral scents can cause respiratory irritation and box avoidance."
                ),
                TrainingStep(
                    id = "litter_2",
                    title = "The Golden Location Rule",
                    instruction = "Place the box in an easily accessible, quiet corner of your home. Avoid placing it near noisy washing machines, food bowls, or in dark, closed utility closets.",
                    vetTip = "Cats like having multiple escape routes when doing their business. Do not trap them in corners where outer dogs or vacuums can startle them."
                ),
                TrainingStep(
                    id = "litter_3",
                    title = "Routine Placement & Timing",
                    instruction = "Gently put your cat in the litter box immediately after meals, immediately after waking up, and after intense play sessions.",
                    vetTip = "Use a small finger or scoop to gently scratch the clean litter in front of them to stimulate their natural scraping instinct."
                ),
                TrainingStep(
                    id = "litter_4",
                    title = "Clean Regularly",
                    instruction = "Scoop clumps once or twice daily, and completely replace the litter and clean the tray once every two weeks.",
                    vetTip = "A cat's nose is twenty times stronger than yours. If the box smells slightly dirty to you, it feels like an absolute landfill to them!"
                )
            )
        ),
        TrainingChapter(
            id = "clicker",
            title = "Clicker Training Foundations",
            subtitle = "Unlocking communication with positive reinforcement",
            description = "Clicker training teaches your cat that a distinct 'click' sound means they did the correct action and a tasty treat is on the way. It is the most effective scientific cat training protocol available.",
            difficulty = "Easy",
            duration = "1 Week",
            vetQuote = "Dr. Mitun Sarkar says: 'Clicker training is a wonderful way to mentally stimulate indoor felines. It helps burn excess energy and forms an incredibly deep emotional bond between cat and owner.'",
            graphicType = "clicker",
            steps = listOf(
                TrainingStep(
                    id = "clicker_1",
                    title = "Charge the Clicker",
                    instruction = "Press your training clicker once, and immediately offer your cat a high-value treat (like a small lick of Churu wet treat or a tiny piece of freeze-dried chicken). Repeat 10-15 times.",
                    vetTip = "Make sure the treat follows the click within 1 second. You want to establish that: [Click] equals [Delicious Treat]."
                ),
                TrainingStep(
                    id = "clicker_2",
                    title = "Verify the Association",
                    instruction = "Wait until your cat is looking away. Click once. If they snap their eyes back to you looking for a treat, congratulations! The clicker is officially charged.",
                    vetTip = "If your cat is startled by the loud click, place the clicker inside your pocket or wrap it in a small towel to muffle the sound."
                ),
                TrainingStep(
                    id = "clicker_3",
                    title = "The 'Touch' Command (Targeting)",
                    instruction = "Hold a wooden chopstick or a pen 2 inches in front of your cat's nose. The moment they snout-touch it out of curiosity, click and reward!",
                    vetTip = "Targeting is the swiss-army knife of training. You can use this target stick to guide them off counters, into carriers, or onto weight scales."
                ),
                TrainingStep(
                    id = "clicker_4",
                    title = "Shape Complex Actions",
                    instruction = "Now, use the touch stick to guide them to spin, sit, or give a high five. Only click the absolute second they execute the precise target movement.",
                    vetTip = "Keep training sessions short! Feline attention spans are brief. Aim for 2 to 3 minutes of training at any given time."
                )
            )
        ),
        TrainingChapter(
            id = "behavior",
            title = "Curbing Scratching & Biting",
            subtitle = "Redirecting innate hunting and scratching instincts",
            description = "Scratching is a physiological necessity for cats to stretch muscles and shed claw sheathes. Biting often stems from over-stimulation or play aggression. We teach them appropriate outlets.",
            difficulty = "Medium",
            duration = "2 Weeks",
            vetQuote = "Dr. Mitun Sarkar says: 'Your sofa is a giant vertical target that feels great. To successfully save your couch, you must provide cardboard scratching alternatives that feel even better, and place them right next to the sofa!'",
            graphicType = "scratch",
            steps = listOf(
                TrainingStep(
                    id = "behavior_1",
                    title = "Provide Perfect Scratching Posts",
                    instruction = "Introduce vertical sisal scratching posts that are at least 32 inches high, and heavy cardboard horizontal scratchers.",
                    vetTip = "The post must be sturdy! If a post wobbles or tips over once when the cat climbs or pulls it, they will be startled and may never touch it again."
                ),
                TrainingStep(
                    id = "behavior_2",
                    title = "Deter Unwanted Scratching Surfaces",
                    instruction = "Place double-sided double-stick cat training tape or foil over active sofa scratch spots. Sprinkle catnip onto the *approved* scratching post next to it.",
                    vetTip = "Do not spray water! Water sprays only teach your cat to scratch the couch when you are not in the room, while ruining your relationship."
                ),
                TrainingStep(
                    id = "behavior_3",
                    title = "Interrupt Play Aggression",
                    instruction = "If your cat bites your hands during play, freeze your hand completely, give a high-pitched 'Ow!', and calmly walk into another room.",
                    vetTip = "Moving your hand away rapidly mimics fleeing prey, which triggers their hunting reflex to bite harder. Freeze and withdraw attention."
                ),
                TrainingStep(
                    id = "behavior_4",
                    title = "Use Wand Toys Only",
                    instruction = "Never use fingers or toes to wrestle with cats. Provide wand-style active toys like feather teasers so your hands are always associated only with affection.",
                    vetTip = "Play should mimic a complete hunting sequence: stalk, chase, pounce, catch, and then a veterinary-approved meal to sleep."
                )
            )
        ),
        TrainingChapter(
            id = "socialization",
            title = "Kitten Socialization Protocol",
            subtitle = "Building a confident, fear-free adult companion",
            description = "The socialization window for felines closes incredibly early—at approximately 12-14 weeks of age. Gradually exposing them to sounds, textures, and foreign people creates a highly robust, friendly adult cat.",
            difficulty = "Medium",
            duration = "Varies",
            vetQuote = "Dr. Mitun Sarkar says: 'A well-socialized kitten welcomes houseguests, travels peacefully, accepts veterinary checkups with minimal stress, and lives a much happier, calmer indoor life.'",
            graphicType = "social",
            steps = listOf(
                TrainingStep(
                    id = "social_1",
                    title = "Desensitize to Vet Carriers",
                    instruction = "Leave the cat carrier open in your peaceful living room as cozy bedding with treats inside. Do not only bring out the carrier for scary clinic visits.",
                    vetTip = "Spray synthetic cat-calming pheromones like Feliway inside the carrier blanket 15 minutes before travel to reduce cortisol levels."
                ),
                TrainingStep(
                    id = "social_2",
                    title = "Desensitize to Paw Handling",
                    instruction = "Gently touch their toes, rub their ears, and examine their teeth while cuddling. Supply a lick of Churu wet treats during each touch session.",
                    vetTip = "This makes future nail trimmings, ear cleaning, and critical dental pill administrations extremely easy and bite-free."
                ),
                TrainingStep(
                    id = "social_3",
                    title = "Sound & Vacuum Exposure",
                    instruction = "Play soft noises like vacuum hums or thunderstorms on your speakers at the lowest audible volume while playing on the carpet, slowly increasing volume over days.",
                    vetTip = "Pairing these scary industrial noises with freeze-dried treats helps build high resilience against household scares."
                )
            )
        ),
        TrainingChapter(
            id = "leash",
            title = "Harness & Leash Adventures",
            subtitle = "Expanding boundaries safely for active cats",
            description = "Yes, cats can walk on leash! This extends intellectual exploration safely while avoiding the extreme dangers of free-roaming life (cars, parasites, predators). We go step-by-step.",
            difficulty = "Advanced",
            duration = "3-4 Weeks",
            vetQuote = "Dr. Mitun Sarkar says: 'Never clip a leash to a regular neck collar; felines have soft windpipes and can slip collars easily. Use a secure H-style jacket harness specifically tailored for felines.'",
            graphicType = "leash",
            steps = listOf(
                TrainingStep(
                    id = "leash_1",
                    title = "Scent Association",
                    instruction = "Place the jacket harness near your cat's food bowl for three days, letting them rub their cheeks and scent-mark it.",
                    vetTip = "Scent is the primary currency of feline safety. If the harness smells like them, it transitions from a scary object into a friendly accessory."
                ),
                TrainingStep(
                    id = "leash_2",
                    title = "First Fitting (Unsnapped)",
                    instruction = "Drape the harness over their back for 15 seconds without buckling it. Treat and remove.",
                    vetTip = "If your cat freezes or falls over as if they are paralyzed, do not panic! Felines have sensory receptors on their guard hairs that tell them they are trapped. Comfort them with tasty salmon treats."
                ),
                TrainingStep(
                    id = "leash_3",
                    title = "Buckled Indoor Wanders",
                    instruction = "Secure the snaps, and let them walk around the house dragging a lightweight leash for 5 minutes. Engage in high-energy play to distract them.",
                    vetTip = "Only reward them with food when the harness is securely on. They will learn that wearing the harness unlocks premium luxury dining!"
                ),
                TrainingStep(
                    id = "leash_4",
                    title = "The Threshold Outdoor Step",
                    instruction = "Carry them out to a quiet backyard patch. Place them down gently and let them decide where to explore. Never tug or guide like a dog.",
                    vetTip = "Let the cat lead. Walks are sniffing meditations, not power strolls! Stand nearby and hold the leash high so it doesn't tangle behind them."
                )
            )
        ),
        TrainingChapter(
            id = "carrier",
            title = "Carrier Comfort & Prep",
            subtitle = "Transform the scary box into a safe sleeping den",
            description = "Most cats only see the carrier before a trip to the vet, creating immediate anxiety. We will teach your cat to love entering the carrier on command using target training.",
            difficulty = "Easy",
            duration = "1 Week",
            vetQuote = "Dr. Mitun Sarkar says: 'A cat who enters their carrier willingly is a safer, happier traveler. This training can be a life-saver during emergency evacuations or moving days.'",
            graphicType = "social",
            steps = listOf(
                TrainingStep(
                    id = "carrier_1",
                    title = "Open Door Exploration",
                    instruction = "Leave the carrier out in a social room constantly with the door removed or secured open. Place comfortable bedding and premium toys inside.",
                    vetTip = "Feeding their regular meals right next to or inside the open carrier removes the immediate 'carrier = vet' scary association."
                ),
                TrainingStep(
                    id = "carrier_2",
                    title = "The Target Guide",
                    instruction = "Use your clicker target stick (from Clicker Training Foundations) to guide your cat's head and front paws into the carrier opening. Click and treat.",
                    vetTip = "Go slow! If your cat is nervous, click and reward just for sniffing the outer entrance of the carrier."
                ),
                TrainingStep(
                    id = "carrier_3",
                    title = "Delectable Den Settling",
                    instruction = "Guide the cat fully inside using the target stick. Click and feed several high-value treats inside the carrier before letting them exit.",
                    vetTip = "Using a lickable treat like Churu allows them to lick happily while inside the carrier, building a solid positive association."
                ),
                TrainingStep(
                    id = "carrier_4",
                    title = "Door Closing Sensitivity",
                    instruction = "Close the door gently for only 5 seconds while feeding tasty treats through the mesh. Slowly increase duration to 5 minutes over several days.",
                    vetTip = "Never lock theoretical door and carry them away immediately. Keep the carrier stationary during the first week of door training to ensure zero panic."
                )
            )
        ),
        TrainingChapter(
            id = "highfive",
            title = "Teaching High-Five",
            subtitle = "Interactive paw-target trick for mental workouts",
            description = "Teaching a high-five uses a cat's natural pawing motion. It's an excellent mental workout, a great way to show off their intelligence, and helps teach gentle handling of their paws.",
            difficulty = "Medium",
            duration = "1-2 Weeks",
            vetQuote = "Dr. Mitun Sarkar says: 'Tricks like High-Five build cognitive flexibility and increase confidence in shy dogs or cats. Plus, it is a fun way for children and guests to interact safely with your pet!'",
            graphicType = "clicker",
            steps = listOf(
                TrainingStep(
                    id = "highfive_1",
                    title = "The Scent Bait",
                    instruction = "Place a smelly treat (like salmon or chicken) in your closed fist. Hold it low, near your cat's nose.",
                    vetTip = "Ensure your cat is awake and active before training. Post-nap is usually a fantastic peak-attention timeframe."
                ),
                TrainingStep(
                    id = "highfive_2",
                    title = "The Paw Lift",
                    instruction = "Natural curiosity will lead your cat to smell your hand, and when they don't get the treat, they will paw at your fist. The absolute millisecond their paw touches your hand, Click and open your fist to reward!",
                    vetTip = "If your cat struggles to lift their paw, try tilting your fist slightly to encourage clawless tapping."
                ),
                TrainingStep(
                    id = "highfive_3",
                    title = "Hand Open Flat",
                    instruction = "Repeat the exercise, but hold your hand flat, open, and vertical, like a wall, slightly higher. Use a verbal cue like 'High Five'. The second they touch your flat hand, Click and reward.",
                    vetTip = "Make sure to hold your hand steady. Moving your hand towards their paw resembles grabbing, which can make them retract."
                ),
                TrainingStep(
                    id = "highfive_4",
                    title = "Generalization & Fun",
                    instruction = "Practice with family members and in different rooms to build a strong response. Never force their paw; let them make the decision to touch your hand.",
                    vetTip = "Keep training sessions cheerful and brief. Two minutes of fun and success is better than ten minutes of frustration."
                )
            )
        )
    )
}
