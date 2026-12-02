-- Update existing demonstration event listings.
-- Preserves event IDs, prices, venues and booking relationships.
-- Concert listings are demonstration data, not actual scheduled events.

BEGIN;

UPDATE events
SET title = 'Interstellar',
    description = 'A team of explorers travels through a wormhole in search of a new home for humanity.',
    duration = '2h 49m',
    genres = 'Sci-Fi, Adventure, Drama'
WHERE id = '1';

UPDATE events
SET title = 'Inception',
    description = 'A skilled thief enters the dreams of others and takes on a mission to plant an idea inside a subconscious mind.',
    duration = '2h 28m',
    genres = 'Sci-Fi, Action, Thriller'
WHERE id = 'movie-001';

UPDATE events
SET title = 'Dune: Part Two',
    description = 'Paul Atreides joins the Fremen on a journey of revenge, survival and the struggle for control of Arrakis.',
    duration = '2h 46m',
    genres = 'Sci-Fi, Adventure, Action'
WHERE id = 'movie-002';

UPDATE events
SET title = 'Coldplay: Music of the Spheres',
    description = 'A sample Coldplay concert featuring popular songs, colourful stage lighting and live musical performances.',
    genres = 'Pop Rock, Alternative Rock, Live Music'
WHERE id = '2';

UPDATE events
SET title = 'Ed Sheeran Live',
    description = 'A sample live concert featuring acoustic guitar performances and popular songs by Ed Sheeran.',
    genres = 'Pop, Acoustic, Live Music'
WHERE id = 'concert-001';

COMMIT;

SELECT id, title, category, city, duration, genres
FROM events
ORDER BY id;