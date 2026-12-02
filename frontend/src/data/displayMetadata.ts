import type { DisplayMetadata, EventItem } from '../types/api'

/**
 * Display metadata and fallback information for movies and events.
 * Used to enrich backend responses and homepage spotlight content.
 */

export const DEFAULT_POSTERS: Record<string, string> = {
  MOVIE: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80',
  CONCERT: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=600&q=80',
  THEATRE: 'https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?auto=format&fit=crop&w=600&q=80',
  WORKSHOP: 'https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=600&q=80',
  DEFAULT: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=600&q=80',
}

export const KNOWN_ITEM_METADATA: Record<string, DisplayMetadata> = {
  '1': {
    posterUrl: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1200&q=80',
    rating: 8.9,
    votesCount: '48.2K',
    duration: '2h 49m',
    genres: ['Sci-Fi', 'Adventure', 'Drama'],
    formats: ['IMAX 3D', '4DX', '2D'],
    languages: ['English', 'Spanish'],
    venue: 'Cineworld Dublin, Parnell St',
    priceFrom: 13.50,
    description: 'A team of explorers travels through a wormhole in search of a new home for humanity.',
  },
  '2': {
    posterUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=1200&q=80',
    rating: 9.4,
    votesCount: '21.5K',
    duration: '3h 30m',
    genres: ['Pop Rock', 'Alternative Rock', 'Live Music'],
    formats: ['Standing GA', 'VIP Lounge'],
    languages: ['Live'],
    venue: '3Arena, North Wall Quay, Dublin',
    priceFrom: 45.00,
    description: 'A sample Coldplay concert featuring popular songs, colourful stage lighting and live musical performances.',
  },
  'movie-001': {
    posterUrl: 'https://images.unsplash.com/photo-1594909122845-11baa439b7bf?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1200&q=80',
    rating: 8.4,
    votesCount: '14.8K',
    duration: '2h 28m',
    genres: ['Sci-Fi', 'Action', 'Thriller'],
    formats: ['Standard 2D', 'Dolby Atmos'],
    languages: ['English'],
    venue: 'Odeon Point Square, Dublin',
    priceFrom: 11.50,
    description: 'A skilled thief enters the dreams of others and takes on a mission to plant an idea inside a subconscious mind.',
  },
  'concert-001': {
    posterUrl: 'https://images.unsplash.com/photo-1465847899084-d164df4dedc6?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=1200&q=80',
    rating: 9.1,
    votesCount: '9.3K',
    duration: '2h 45m',
    genres: ['Pop', 'Acoustic', 'Live Music'],
    formats: ['General Admission'],
    languages: ['Live Audio'],
    venue: 'The Olympia Theatre, Dublin',
    priceFrom: 32.00,
    description: 'A sample live concert featuring acoustic guitar performances and popular songs by Ed Sheeran.',
  },
  'movie-002': {
    posterUrl: 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=1200&q=80',
    rating: 8.7,
    votesCount: '31.0K',
    duration: '2h 46m',
    genres: ['Sci-Fi', 'Adventure', 'Action'],
    formats: ['IMAX 2D', 'Standard'],
    languages: ['English'],
    venue: 'The Gate Cinema, Cork',
    priceFrom: 12.00,
    description: 'Paul Atreides joins the Fremen on a journey of revenge, survival and the struggle for control of Arrakis.',
  },
}

/**
 * Featured spotlights for the Hero banner.
 */
export const SPOTLIGHT_ITEMS: EventItem[] = [
  {
    id: 'spotlight-1',
    title: 'Interstellar',
    category: 'MOVIE',
    city: 'Dublin',
    date: 'Available Now',
    posterUrl: 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=1600&q=80',
    rating: 9.2,
    votesCount: '78.4K',
    duration: '2h 49m',
    genres: ['Sci-Fi', 'Adventure', 'Drama'],
    formats: ['IMAX 70MM', 'Dolby Cinema', '4DX'],
    languages: ['English'],
    venue: 'Cineworld IMAX, Dublin',
    priceFrom: 16.50,
    description: 'A team of explorers travels through a wormhole in search of a new home for humanity.',
  },
  {
    id: 'spotlight-2',
    title: 'Coldplay: Music of the Spheres',
    category: 'CONCERT',
    city: 'Dublin',
    date: 'Available Now',
    posterUrl: 'https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=1600&q=80',
    rating: 9.6,
    votesCount: '45.1K',
    duration: '3h 30m',
    genres: ['Pop Rock', 'Alternative Rock', 'Live Music'],
    formats: ['General Admission', 'VIP Golden Circle'],
    languages: ['Live Audio'],
    venue: '3Arena Dublin',
    priceFrom: 49.00,
    description: 'A sample Coldplay concert featuring popular songs, colourful stage lighting and live musical performances.',
  },
  {
    id: 'spotlight-3',
    title: 'Dune: Part Two',
    category: 'MOVIE',
    city: 'Cork',
    date: 'Available Now',
    posterUrl: 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=600&q=80',
    backdropUrl: 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=1600&q=80',
    rating: 8.8,
    votesCount: '29.3K',
    duration: '2h 46m',
    genres: ['Sci-Fi', 'Adventure', 'Action'],
    formats: ['Digital 2D', 'Recliner Screen'],
    languages: ['English'],
    venue: 'The Gate Cinema, Cork',
    priceFrom: 12.50,
    description: 'Paul Atreides joins the Fremen on a journey of revenge, survival and the struggle for control of Arrakis.',
  },
]

export const POPULAR_CITIES = ['All Cities', 'Dublin', 'Cork', 'Galway', 'Limerick']